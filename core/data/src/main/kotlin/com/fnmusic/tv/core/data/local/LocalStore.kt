package com.fnmusic.tv.core.data.local

import android.content.Context
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class LocalStore(context: Context, val database: AppDatabase = AppDatabase.create(context)) {
    private val dao = database.dao()
    private val databaseFile = context.getDatabasePath(AppDatabase.NAME)
    private val budgetMutex = Mutex()
    private var estimatedPayloadBytes: Long? = null
    private var estimatedPhysicalBytes: Long? = null
    private var unverifiedPhysicalGrowth = 0L
    private var writesSinceBudgetAudit = 0
    internal var budgetAuditCount = 0
        private set
    internal var spaceReclaimCount = 0
        private set

    suspend fun account(namespace: String): AccountStateEntity? = dao.account(namespace)

    suspend fun saveQueue(namespace: String, queueJson: String?) {
        ensureAccount(namespace)
        dao.updateQueue(namespace, queueJson, now())
    }

    suspend fun saveFrozenQueue(namespace: String, queueJson: String?) {
        ensureAccount(namespace)
        dao.updateFrozenQueue(namespace, queueJson, now())
    }

    suspend fun savePlaybackSnapshot(namespace: String, snapshotJson: String?) {
        ensureAccount(namespace)
        dao.updatePlaybackSnapshot(namespace, snapshotJson, now())
    }

    suspend fun saveSettings(
        namespace: String,
        style: String,
        budget: String,
        onlineLyricsMatchingEnabled: Boolean = true,
    ) {
        ensureAccount(namespace)
        dao.updateSettings(namespace, style, budget, onlineLyricsMatchingEnabled, now())
    }

    // touch 节流：命中缓存不再每次都写 accessedAt（读多写少的键 5 分钟内只写一次）。
    // accessedAt 只服务于 LRU 淘汰顺序，5 分钟粒度对淘汰决策无损。
    private val recentTouches = java.util.concurrent.ConcurrentHashMap<String, Long>()
    private val TOUCH_THROTTLE_MS = 5 * 60 * 1_000L

    private suspend fun touchThrottled(key: String, touch: suspend () -> Unit) {
        val nowMs = now()
        val last = recentTouches[key]
        if (last != null && nowMs - last < TOUCH_THROTTLE_MS) return
        recentTouches[key] = nowMs
        if (recentTouches.size > 2048) {
            val iterator = recentTouches.entries.iterator()
            while (iterator.hasNext()) {
                if (nowMs - iterator.next().value > TOUCH_THROTTLE_MS) iterator.remove()
            }
        }
        touch()
    }

    suspend fun page(namespace: String, sourceKey: String, page: Int): CachedPageEntity? =
        dao.page(namespace, sourceKey, page)?.also {
            touchThrottled("$namespace|$sourceKey|$page") { dao.touchPage(namespace, sourceKey, page, now()) }
        }

    suspend fun savePage(entity: CachedPageEntity) {
        dao.upsertPage(entity)
        recordEvictableWrite(entity.payload)
    }

    suspend fun deletePages(namespace: String, sourceKey: String) {
        dao.deletePagesBySource(namespace, sourceKey)
    }

    suspend fun lyric(namespace: String, trackGuid: String): CachedLyricEntity? =
        dao.lyric(namespace, trackGuid)?.also { dao.touchLyric(namespace, trackGuid, now()) }

    suspend fun saveLyric(entity: CachedLyricEntity) {
        dao.upsertLyric(entity)
        recordEvictableWrite(entity.payload)
    }

    suspend fun matchedLyric(namespace: String, trackGuid: String): CachedMatchedLyricEntity? =
        dao.matchedLyric(namespace, trackGuid)?.also {
            touchThrottled("$namespace|ml|$trackGuid") { dao.touchMatchedLyric(namespace, trackGuid, now()) }
        }

    suspend fun saveMatchedLyric(entity: CachedMatchedLyricEntity) {
        dao.upsertMatchedLyric(entity)
        recordEvictableWrite(entity.payload)
    }

    suspend fun index(namespace: String, key: String): CachedIndexEntity? =
        dao.index(namespace, key)?.also {
            touchThrottled("$namespace|ix|$key") { dao.touchIndex(namespace, key, now()) }
        }

    suspend fun saveIndex(entity: CachedIndexEntity) {
        dao.upsertIndex(entity)
        recordEvictableWrite(entity.payload)
    }

    suspend fun deleteIndex(namespace: String, key: String) {
        dao.deleteIndexByKey(namespace, key)
    }

    /** 收藏时间批量写入（收藏成功/首次对账回填），同 guid 覆盖即"重复收藏刷新时间"。 */
    suspend fun recordFavoriteTimes(namespace: String, times: Map<String, Long>) {
        if (times.isEmpty()) return
        dao.upsertFavoriteTimes(times.map { (trackGuid, favoritedAt) ->
            FavoriteTimeEntity(namespace = namespace, trackGuid = trackGuid, favoritedAt = favoritedAt)
        })
    }

    suspend fun favoriteTimes(namespace: String): Map<String, Long> =
        dao.favoriteTimes(namespace).associate { it.trackGuid to it.favoritedAt }

    suspend fun deleteFavoriteTime(namespace: String, trackGuid: String) {
        dao.deleteFavoriteTime(namespace, trackGuid)
    }

    suspend fun deleteFavoriteTimes(namespace: String, trackGuids: Collection<String>) {
        if (trackGuids.isEmpty()) return
        trackGuids.chunked(500).forEach { chunk ->
            dao.deleteFavoriteTimesByGuids(namespace, chunk)
        }
    }

    suspend fun clearNamespace(namespace: String, includeEssential: Boolean) = budgetMutex.withLock {
        dao.deletePages(namespace)
        dao.deleteLyrics(namespace)
        dao.deleteMatchedLyrics(namespace)
        dao.deleteIndexes(namespace)
        // 收藏时间跟着账号走：仅移除账号本体时清掉（清缓存/清可淘汰项都保留它）。
        if (includeEssential) dao.deleteFavoriteTimes(namespace)
        if (includeEssential) dao.deleteAccount(namespace)
        reclaimSpace()
        resetBudgetEstimate()
    }

    suspend fun clearAllEvictable() = budgetMutex.withLock {
        dao.deleteAllPages()
        dao.deleteAllLyrics()
        dao.deleteAllMatchedLyrics()
        dao.deleteAllIndexes()
        reclaimSpace()
        estimatedPayloadBytes = 0L
        estimatedPhysicalBytes = physicalBytes()
        unverifiedPhysicalGrowth = 0L
        writesSinceBudgetAudit = 0
    }

    suspend fun physicalBytes(): Long = withContext(Dispatchers.IO) {
        listOf(databaseFile, File("${databaseFile.path}-wal"), File("${databaseFile.path}-shm"))
            .filter(File::isFile)
            .sumOf(File::length)
    }

    private suspend fun ensureAccount(namespace: String) {
        dao.ensureAccount(AccountStateEntity(namespace = namespace, updatedAt = now()))
    }

    private suspend fun recordEvictableWrite(payload: String) = budgetMutex.withLock {
        val payloadBytes = payload.encodeToByteArray().size.toLong()
        val nextEstimate = estimatedPayloadBytes?.plus(payloadBytes)
        val nextPhysicalEstimate = estimatedPhysicalBytes?.plus(payloadBytes)
        unverifiedPhysicalGrowth += payloadBytes
        writesSinceBudgetAudit += 1
        estimatedPayloadBytes = nextEstimate
        estimatedPhysicalBytes = nextPhysicalEstimate
        val shouldAudit = nextEstimate == null ||
            nextPhysicalEstimate == null ||
            nextEstimate > AppDatabase.EVICTABLE_PAYLOAD_TARGET_BYTES ||
            nextPhysicalEstimate > AppDatabase.MAX_DATABASE_BYTES ||
            unverifiedPhysicalGrowth >= MAX_UNVERIFIED_PHYSICAL_GROWTH_BYTES ||
            writesSinceBudgetAudit >= MAX_WRITES_WITHOUT_BUDGET_AUDIT
        if (shouldAudit) auditBudget()
    }

    private suspend fun auditBudget() {
        budgetAuditCount += 1
        var payloadBytes = totalPayloadBytes()
        var physicalBytes = physicalBytes()
        var removedSinceReclaim = false
        // 淘汰批放大 4 倍：此前每 32 行就重跑一次全表 SUM 审计（近乎全库顺序读）
        while (payloadBytes > AppDatabase.EVICTABLE_PAYLOAD_TARGET_BYTES) {
            val batch = EVICTION_BATCH * 4
            val removed = dao.evictOldestPages(batch) +
                dao.evictOldestLyrics(batch) +
                dao.evictOldestMatchedLyrics(batch) +
                dao.evictOldestIndexes(batch)
            if (removed == 0) break
            removedSinceReclaim = true
            payloadBytes = totalPayloadBytes()
        }
        if (removedSinceReclaim) {
            reclaimSpace()
            physicalBytes = physicalBytes()
        }
        while (physicalBytes > AppDatabase.MAX_DATABASE_BYTES) {
            val removed = dao.evictOldestPages(EVICTION_BATCH) +
                dao.evictOldestLyrics(EVICTION_BATCH) +
                dao.evictOldestMatchedLyrics(EVICTION_BATCH) +
                dao.evictOldestIndexes(EVICTION_BATCH)
            if (removed == 0) break
            payloadBytes = totalPayloadBytes()
            reclaimSpace()
            physicalBytes = physicalBytes()
        }
        estimatedPayloadBytes = payloadBytes
        estimatedPhysicalBytes = physicalBytes
        unverifiedPhysicalGrowth = 0L
        writesSinceBudgetAudit = 0
    }

    private fun resetBudgetEstimate() {
        estimatedPayloadBytes = null
        estimatedPhysicalBytes = null
        unverifiedPhysicalGrowth = 0L
        writesSinceBudgetAudit = 0
    }

    private suspend fun totalPayloadBytes(): Long = dao.totalPayloadBytes()

    private suspend fun checkpoint() = withContext(Dispatchers.IO) {
        database.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(TRUNCATE)").close()
    }

    private suspend fun reclaimSpace() = withContext(Dispatchers.IO) {
        spaceReclaimCount += 1
        database.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(TRUNCATE)").close()
        database.openHelper.writableDatabase.query("PRAGMA incremental_vacuum(1024)").close()
    }

    private fun now(): Long = System.currentTimeMillis()

    private companion object {
        const val EVICTION_BATCH = 32
        const val MAX_UNVERIFIED_PHYSICAL_GROWTH_BYTES = 4L * 1024L * 1024L
        const val MAX_WRITES_WITHOUT_BUDGET_AUDIT = 128
    }
}

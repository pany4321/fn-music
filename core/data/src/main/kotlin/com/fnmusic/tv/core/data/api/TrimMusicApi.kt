package com.fnmusic.tv.core.data.api

import com.fnmusic.tv.core.data.server.NormalizedServer
import com.fnmusic.tv.core.data.server.ConnectionAccess
import com.fnmusic.tv.core.model.AppError
import com.fnmusic.tv.core.model.AppException
import java.io.IOException
import java.security.MessageDigest
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.JsonElement
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import javax.net.ssl.HttpsURLConnection
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response

class TrimMusicApi(
    private val server: NormalizedServer,
    private val client: OkHttpClient,
    private val token: () -> String?,
    private val access: ConnectionAccess = ConnectionAccess(),
) {
    fun apiBase(): String = server.apiBase.toString()
    suspend fun systemConfig(): SystemConfigDto = get("sys/config", authenticated = false)

    suspend fun login(username: String, password: String, deviceId: String): LoginResultDto {
        val passwordChars = password.toCharArray()
        return try {
            login(username, PasswordHash.fromPlaintext(passwordChars), deviceId)
        } finally {
            passwordChars.fill('\u0000')
        }
    }

    internal suspend fun login(username: String, password: PasswordHash, deviceId: String): LoginResultDto =
        post(
            "user/password-login",
            PasswordLoginRequest(username, password.encoded, deviceId),
            authenticated = false,
        )

    suspend fun me(): UserDto = get("user/me")

    suspend fun logout() {
        val builder = Request.Builder().url(server.resolveApi("user/logout"))
            .post(ByteArray(0).toRequestBody())
        executeUnit(builder, authenticated = true)
    }

    suspend fun playlists(): List<PlaylistDto> = get<PageListDto<PlaylistDto>>("playlist/list").list

    suspend fun playlist(guid: String): PlaylistDetailDto = get("playlist/detail", "guid" to guid)

    suspend fun playlistTracks(guid: String, page: Int, size: Int = 50): SortedPageListDto<TrackDto> =
        get("track/playlist-detail/list", "playlistGUID" to guid, "page" to page, "size" to size, "sort" to "trackAddedAt,desc")

    suspend fun artists(page: Int, size: Int = 50): SortedPageListDto<ArtistDto> =
        get("artist/list", "page" to page, "size" to size, "sort" to "trackCount,desc")

    suspend fun artist(guid: String): ArtistDto = get("artist/detail", "guid" to guid)

    suspend fun artistTracks(guid: String, page: Int, size: Int = 50): SortedPageListDto<TrackDto> =
        get("track/artist-detail/list", "artistGUID" to guid, "page" to page, "size" to size, "sort" to "createdAt,desc")

    suspend fun artistAlbums(guid: String, page: Int, size: Int = 50): SortedPageListDto<AlbumDto> =
        get("album/artist-detail/list", "artistGUID" to guid, "page" to page, "size" to size, "sort" to "newTrackAddedAt,desc")

    suspend fun albums(page: Int, size: Int = 50): SortedPageListDto<AlbumDto> =
        get("album/list", "page" to page, "size" to size, "sort" to "newTrackAddedAt,desc")

    suspend fun album(guid: String): AlbumDto = get("album/detail", "guid" to guid)

    suspend fun albumTracks(guid: String, page: Int, size: Int = 50): SortedPageListDto<TrackDto> =
        get("track/album-detail/list", "albumGUID" to guid, "page" to page, "size" to size, "sort" to "trackNo,asc")

    suspend fun allTracks(page: Int, size: Int = 50): SortedPageListDto<TrackDto> =
        get("track/list", "page" to page, "size" to size, "sort" to "createdAt,desc")

    suspend fun favoriteTracks(page: Int, size: Int = 50): PageListDto<TrackDto> =
        get("favorite-track/list", "page" to page, "size" to size, "sort" to "favoriteAt,desc")

    suspend fun playHistory(page: Int, size: Int = 50): PageListDto<TrackDto> =
        get("play-history/list", "page" to page, "size" to size)

    suspend fun recentlyAddedTracks(page: Int, size: Int = 50): SortedPageListDto<TrackDto> =
        get("track/list", "page" to page, "size" to size, "sort" to "createdAt,desc")

    suspend fun genres(page: Int, size: Int = 50): PageListDto<GenreDto> =
        get("genre/list", "page" to page, "size" to size)

    suspend fun genreTracks(guid: String, page: Int, size: Int = 50): SortedPageListDto<TrackDto> =
        get(
            "track/genre-detail/list",
            "genreGUID" to guid,
            "page" to page,
            "size" to size,
            "sort" to "title,asc",
        )

    // 实测返回 {"data":{"list":[...]}}，与 playlist/list 同构，必须按 PageListDto 解包。
    suspend fun playlistBatchDetail(guids: List<String>): List<PlaylistDetailDto> =
        get<PageListDto<PlaylistDetailDto>>("playlist/batch-detail", "guids" to guids.joinToString(",")).list

    suspend fun searchTracks(query: String, page: Int, size: Int = 20): SortedPageListDto<TrackDto> =
        get("search/track", "q" to query, "page" to page, "size" to size)

    suspend fun searchArtists(query: String, page: Int, size: Int = 20): SortedPageListDto<ArtistDto> =
        get("search/artist", "q" to query, "page" to page, "size" to size)

    suspend fun searchAlbums(query: String, page: Int, size: Int = 20): SortedPageListDto<AlbumDto> =
        get("search/album", "q" to query, "page" to page, "size" to size)

    suspend fun removeFromPlaylist(guid: String, trackGUIDs: List<String>) {
        postUnit("playlist/remove-track", PlaylistAddTrackRequest(guid, trackGUIDs))
    }

    suspend fun addToPlaylist(guid: String, trackGUIDs: List<String>) {
        postUnit("playlist/add-track", PlaylistAddTrackRequest(guid, trackGUIDs))
    }

    /**
     * 新建歌单：POST playlist/create {coverId, name}，返回新歌单 guid。
     * 契约来自 fnOS 客户端的歌单导入脚本（实测可用）。
     */
    suspend fun createPlaylist(coverId: String, name: String): String {
        val result: PlaylistCreateResultDto = post("playlist/create", PlaylistCreateRequest(coverId, name))
        return result.guidOrNull() ?: throw AppException(AppError.Unknown("playlist_create_no_guid"))
    }

    /**
     * 删除歌单：POST playlist/delete {"guid": guid}。
     * 端点命名按 create/remove-track 的规律推测（仓库无 fn API 文档），
     * 服务端不支持时会以 HTTP 错误浮出，UI 层提示"当前音乐源不支持删除歌单"。
     */
    suspend fun deletePlaylist(guid: String) {
        postUnit("playlist/delete", PlaylistDeleteRequest(guid))
    }

    /**
     * 播放上报：POST event/report（track_play 事件）。
     * 协议取自官方 Web 客户端（飞牛音乐），失败提示文案即"播放历史记录失败"；
     * 服务端按 trackGUID 去重、刷新最近播放时间，重复播放不产生多条历史。
     */
    suspend fun reportTrackPlayed(trackGuid: String) {
        postUnit(
            "event/report",
            EventReportRequest(
                events = listOf(
                    EventReportEvent(
                        eventType = EVENT_TYPE_TRACK_PLAY,
                        occurredAt = System.currentTimeMillis(),
                        payload = EventTrackPlayPayload(trackGuid),
                    ),
                ),
            ),
        )
    }

    suspend fun createFavorite(trackGuid: String) {
        postUnit("favorite-track/create", FavoriteTrackRequest(trackGuid))
    }

    suspend fun deleteFavorite(trackGuid: String) {
        postUnit("favorite-track/delete", FavoriteTrackRequest(trackGuid))
    }

    suspend fun sharedLibraries(): List<SharedLibraryDto> = get<ListDto<SharedLibraryDto>>("shared-library/list").list

    suspend fun metadata(guid: String): TrackMetadataDto = get("track/metadata", "guid" to guid)

    suspend fun lyrics(guid: String): LyricListDto = get("lyric/list", "trackGUID" to guid)

    suspend fun roamStart(deviceId: String): RoamStartDto? = getNullable("track/roam-start", "deviceId" to deviceId)

    suspend fun roamNext(deviceId: String, roamId: String): RoamWindowDto =
        get("track/roam-next", "deviceId" to deviceId, "relativeRoamId" to roamId)

    suspend fun roamPrevious(deviceId: String, roamId: String): RoamWindowDto =
        get("track/roam-previous", "deviceId" to deviceId, "relativeRoamId" to roamId)

    fun streamUrl(guid: String) = server.resolveApi("track/stream").newBuilder().addQueryParameter("guid", guid).build()

    fun coverUrl(coverId: String, size: Int?) = server.resolveApi("static/cover").newBuilder()
        .addQueryParameter("coverId", coverId)
        .apply { if (size != null) addQueryParameter("size", size.toString()) }
        .build()

    suspend fun cover(coverId: String, size: Int?): ByteArray = executeBytes(
        Request.Builder().url(coverUrl(coverId, size)),
        authenticated = true,
    )

    private suspend inline fun <reified T> get(path: String, authenticated: Boolean = true): T =
        execute(Request.Builder().url(server.resolveApi(path)), authenticated)

    private suspend inline fun <reified T> get(path: String, vararg query: Pair<String, Any>): T {
        val url = server.resolveApi(path).newBuilder().apply {
            query.forEach { (name, value) -> addQueryParameter(name, value.toString()) }
        }.build()
        return execute(Request.Builder().url(url), true)
    }

    private suspend inline fun <reified T> getNullable(path: String, vararg query: Pair<String, Any>): T? {
        val url = server.resolveApi(path).newBuilder().apply {
            query.forEach { (name, value) -> addQueryParameter(name, value.toString()) }
        }.build()
        return executeNullable(Request.Builder().url(url), true)
    }

    private suspend inline fun <reified RequestType, reified ResponseType> post(
        path: String,
        body: RequestType,
        authenticated: Boolean = true,
    ): ResponseType {
        val json = ApiDecoder.json.encodeToString(body)
        val builder = Request.Builder().url(server.resolveApi(path))
            .post(json.toRequestBody("application/json".toMediaType()))
        return execute(builder, authenticated)
    }

    private suspend inline fun <reified RequestType> postUnit(
        path: String,
        body: RequestType,
    ) {
        val json = ApiDecoder.json.encodeToString(body)
        val builder = Request.Builder().url(server.resolveApi(path))
            .post(json.toRequestBody("application/json".toMediaType()))
        executeUnit(builder, authenticated = true)
    }

    private suspend inline fun <reified T> execute(builder: Request.Builder, authenticated: Boolean): T =
        executeResponse(builder, authenticated) { response -> ApiDecoder.decode<T>(response.body.string()) }

    private suspend inline fun <reified T> executeNullable(builder: Request.Builder, authenticated: Boolean): T? =
        executeResponse(builder, authenticated) { response -> ApiDecoder.decodeNullable<T>(response.body.string()) }

    private suspend fun executeBytes(builder: Request.Builder, authenticated: Boolean): ByteArray =
        executeResponse(builder, authenticated) { response ->
            if (response.header("Content-Type")?.contains("json", ignoreCase = true) == true) {
                ApiDecoder.decode<JsonElement>(response.body.string())
                throw AppException(AppError.Unknown("invalid_json"))
            }
            response.body.bytes().takeIf(ByteArray::isNotEmpty) ?: throw AppException(AppError.Empty)
        }

    private suspend fun executeUnit(builder: Request.Builder, authenticated: Boolean) =
        executeResponse(builder, authenticated) { response -> ApiDecoder.decodeUnit(response.body.string()) }

    private suspend fun <T> executeResponse(
        builder: Request.Builder,
        authenticated: Boolean,
        decode: (Response) -> T,
    ): T {
        val authToken = if (authenticated) token() ?: throw AppException(AppError.Unauthenticated) else null
        for ((name, value) in access.headers(authToken)) {
            builder.header(name, value)
        }
        return suspendCancellableCoroutine { continuation ->
            val activeCall = AtomicReference<Call?>(null)
            fun enqueue(request: Request, redirects: Int) {
                val call = client.newCall(request)
                activeCall.set(call)
                if (continuation.isCancelled) {
                    call.cancel()
                    return
                }
                call.enqueue(
                    object : Callback {
                        override fun onFailure(call: Call, e: IOException) {
                            if (continuation.isActive) continuation.resumeWithException(e.asRequestFailure())
                        }

                        override fun onResponse(call: Call, response: Response) {
                            if (access.relayMode && response.isRedirect && redirects < MAX_RELAY_REDIRECTS) {
                                val next = response.header("Location")?.let { request.url.resolve(it) }
                                response.close()
                                if (!continuation.isActive) return
                                if (next == null || (request.url.isHttps && !next.isHttps)) {
                                    continuation.resumeWithException(AppException(AppError.NetworkUnavailable))
                                } else {
                                    val nextBuilder = request.newBuilder().url(next)
                                    val sameHost = next.host.equals(request.url.host, ignoreCase = true)
                                    if (!sameHost && !isTrustedRelayRedirectHost(next.host)) {
                                        nextBuilder.removeHeader("Authorization")
                                        nextBuilder.removeHeader("Cookie")
                                        nextBuilder.removeHeader("x-access-code")
                                    }
                                    enqueue(nextBuilder.build(), redirects + 1)
                                }
                                return
                            }
                            val result = runCatching {
                                response.use {
                                    classifyStatus(it)
                                    decode(it)
                                }
                            }
                            if (!continuation.isActive) return
                            result.fold(
                                onSuccess = continuation::resume,
                                onFailure = { continuation.resumeWithException(it.asRequestFailure()) },
                            )
                        }
                    },
                )
            }
            continuation.invokeOnCancellation { activeCall.get()?.cancel() }
            enqueue(builder.build(), redirects = 0)
        }
    }

    private fun Throwable.asRequestFailure(): Throwable = when (this) {
        is CancellationException, is AppException -> this
        is IOException -> AppException(
            AppError.NetworkUnavailable,
            ApiRequestFailure(retryable = true, cause = this),
        )
        else -> this
    }

    private fun classifyStatus(response: Response) {
        when {
            response.code == 401 -> throw AppException(
                AppError.Unauthenticated,
                ApiRequestFailure(retryable = false, statusCode = response.code),
            )
            response.code == 404 -> throw AppException(
                AppError.NotFound,
                ApiRequestFailure(retryable = false, statusCode = response.code),
            )
            response.isRedirect -> throw AppException(
                AppError.NetworkUnavailable,
                ApiRequestFailure(retryable = false, statusCode = response.code),
            )
            !response.isSuccessful -> throw AppException(
                AppError.NetworkUnavailable,
                ApiRequestFailure(
                    retryable = response.code == 408 || response.code == 429 || response.code >= 500,
                    statusCode = response.code,
                ),
            )
        }
    }

    companion object {
        private const val MAX_RELAY_REDIRECTS = 5

        /** 官方客户端事件枚举：TrackPlay = "track_play"。 */
        private const val EVENT_TYPE_TRACK_PLAY = "track_play"

        private fun isTrustedRelayRedirectHost(host: String): Boolean {
            val normalized = host.lowercase()
            return normalized == "5ddd.com" || normalized.endsWith(".5ddd.com")
        }

        // 进程内共享同一实例：连接池与 Dispatcher 全局复用——连接/恢复重试/换源此前
        // 每次都新建 client，旧实例的空闲连接要等 GC/5 分钟超时才释放。所有调用方
        // 配置完全相同，共享无行为差异；需要覆盖超时的调用方用 newBuilder() 派生（继承池）。
        private val sharedClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .followRedirects(false)
                .followSslRedirects(false)
                // 不再对 HTTP/1.1 强制 `Connection: close`（上游遗留、无文档动机）：它杀死了
                // keep-alive，让首屏约百张封面每张都付一次 TCP(+TLS) 握手。HTTPS 下协商 h2 本来
                // 就不受影响；纯 HTTP 局域网实测 keep-alive 每请求省 ~8ms、广域网差距更大。
                // 恢复 OkHttp 默认的"陈旧连接静默重试"，避免复用连接偶发失败变成封面加载失败。
                .connectTimeout(5, TimeUnit.SECONDS)
                .callTimeout(20, TimeUnit.SECONDS)
                .hostnameVerifier(NasHostnameVerifier(HttpsURLConnection.getDefaultHostnameVerifier()))
                .build()
        }

        fun client(): OkHttpClient = sharedClient
    }
}

@JvmInline
internal value class PasswordHash private constructor(val encoded: String) {
    companion object {
        fun fromPlaintext(password: CharArray): PasswordHash {
            val bytes = password.concatToString().toByteArray(Charsets.UTF_8)
            return try {
                PasswordHash(MessageDigest.getInstance("SHA-256").digest(bytes).toHex())
            } finally {
                bytes.fill(0)
            }
        }

        fun parse(encoded: String): PasswordHash? = encoded
            .takeIf { it.length == SHA256_HEX_LENGTH && it.all(::isLowercaseHex) }
            ?.let(::PasswordHash)

        private const val SHA256_HEX_LENGTH = 64
    }
}

private fun ByteArray.toHex(): String {
    val hex = "0123456789abcdef"
    return buildString(size * 2) {
        this@toHex.forEach { byte ->
            val value = byte.toInt() and 0xff
            append(hex[value ushr 4])
            append(hex[value and 0x0f])
        }
    }
}

private fun isLowercaseHex(value: Char): Boolean = value in '0'..'9' || value in 'a'..'f'

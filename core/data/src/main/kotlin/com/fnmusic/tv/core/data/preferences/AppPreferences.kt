package com.fnmusic.tv.core.data.preferences

import android.content.Context
import com.fnmusic.tv.core.data.local.LocalStore
import com.fnmusic.tv.core.model.AppTheme
import com.fnmusic.tv.core.model.PlayerStyle
import com.fnmusic.tv.core.model.UiScaleMode
import com.fnmusic.tv.core.model.preferences.AppPreferencesState
import com.fnmusic.tv.core.model.preferences.CacheBudget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class AppPreferences(context: Context, private val localStore: LocalStore) {
    private val store = context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(read())
    val state: StateFlow<AppPreferencesState> = _state.asStateFlow()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var namespace: String? = null

    // Device-scoped (car-unit) behavior, deliberately outside the account-scoped
    // AppPreferencesState so namespace binds never reset it. Defaults to on:
    // one Back press killing the whole app mid-drive reads like a crash.
    private val _backgroundBackExit = MutableStateFlow(store.getBoolean(BACKGROUND_BACK_EXIT, true))
    val backgroundBackExit: StateFlow<Boolean> = _backgroundBackExit.asStateFlow()

    fun setBackgroundBackExitEnabled(enabled: Boolean) {
        store.edit().putBoolean(BACKGROUND_BACK_EXIT, enabled).apply()
        _backgroundBackExit.value = enabled
    }

    // 界面主题：设备级偏好（与车载返回键行为同类），改动即时生效。
    private val _theme = MutableStateFlow(
        AppTheme.entries.firstOrNull { it.name == store.getString(THEME, null) } ?: AppTheme.CoralNight,
    )
    val theme: StateFlow<AppTheme> = _theme.asStateFlow()

    fun setTheme(value: AppTheme) {
        store.edit().putString(THEME, value.name).apply()
        _theme.value = value
    }

    // 界面缩放：设备级偏好（车机 1.5 倍为标准档），即时生效。
    private val _uiScale = MutableStateFlow(
        UiScaleMode.entries.firstOrNull { it.name == store.getString(UI_SCALE, null) } ?: UiScaleMode.Auto,
    )
    val uiScale: StateFlow<UiScaleMode> = _uiScale.asStateFlow()

    fun setUiScale(value: UiScaleMode) {
        store.edit().putString(UI_SCALE, value.name).apply()
        _uiScale.value = value
    }

    // ---- 搜索历史：设备级、按账号命名空间隔离（不动数据库，避免 schema 迁移）----

    fun searchHistory(namespace: String): List<String> {
        val raw = store.getString(SEARCH_HISTORY_PREFIX + namespace, null) ?: return emptyList()
        if (raw.trimStart().startsWith("[")) {
            return runCatching { Json.decodeFromString<List<String>>(raw) }
                .getOrNull()
                ?.map(String::trim)
                ?.filter(String::isNotBlank)
                .orEmpty()
        }
        // Legacy space-delimited fallback.
        return raw.split(SEARCH_HISTORY_SEPARATOR).filter(String::isNotBlank)
    }

    /** 记录一次有效搜索（点击结果时调用）：去重后置顶，最多保留 5 条。 */
    fun recordSearch(namespace: String, query: String) {
        val trimmed = query.trim().take(MAX_SEARCH_HISTORY_LENGTH)
        if (trimmed.isBlank()) return
        val next = (listOf(trimmed) + searchHistory(namespace).filterNot { it.equals(trimmed, ignoreCase = true) })
            .take(MAX_SEARCH_HISTORY)
        store.edit().putString(SEARCH_HISTORY_PREFIX + namespace, Json.encodeToString(next)).apply()
    }

    fun clearSearchHistory(namespace: String) {
        store.edit().remove(SEARCH_HISTORY_PREFIX + namespace).apply()
    }

    /**
     * 卡片叠层封面（随机漫游 / 全部歌单）：沿用上次启动取到的那组封面，
     * 首屏直接用图片缓存画出来，避免每次启动都要等一轮随机取数和下载。
     */
    fun homeDeck(key: String): List<String> =
        store.getString(HOME_DECK_PREFIX + key, null)
            ?.split(DECK_SEPARATOR)
            ?.filter(String::isNotBlank)
            .orEmpty()

    fun saveHomeDeck(key: String, coverIds: List<String>) {
        if (coverIds.isEmpty()) return
        store.edit().putString(HOME_DECK_PREFIX + key, coverIds.joinToString(DECK_SEPARATOR)).apply()
    }

    suspend fun bindNamespace(value: String) {
        namespace = value
        val account = localStore.account(value)
        val migratedNamespace = store.getString(MIGRATED_NAMESPACE, null)
        val initial = when {
            account != null -> AppPreferencesState(
                playerStyle = account.playerStyle?.let { runCatching { PlayerStyle.valueOf(it) }.getOrNull() } ?: PlayerStyle.Poster,
                cacheBudget = account.cacheBudget?.let { runCatching { CacheBudget.valueOf(it) }.getOrNull() } ?: CacheBudget.Default,
                onlineLyricsMatchingEnabled = account.onlineLyricsMatchingEnabled,
            )
            migratedNamespace == null -> read().also { store.edit().putString(MIGRATED_NAMESPACE, value).apply() }
            else -> AppPreferencesState()
        }
        _state.value = initial
        store.edit()
            .putString(PLAYER_STYLE, initial.playerStyle.name)
            .putString(CACHE_BUDGET, initial.cacheBudget.name)
            .putBoolean(ONLINE_LYRICS_MATCHING, initial.onlineLyricsMatchingEnabled)
            .apply()
        localStore.saveSettings(
            value,
            initial.playerStyle.name,
            initial.cacheBudget.name,
            initial.onlineLyricsMatchingEnabled,
        )
    }

    fun setPlayerStyle(style: PlayerStyle) {
        store.edit().putString(PLAYER_STYLE, style.name).apply()
        _state.value = _state.value.copy(playerStyle = style)
        persist()
    }

    fun setCacheBudget(budget: CacheBudget) {
        store.edit().putString(CACHE_BUDGET, budget.name).apply()
        _state.value = _state.value.copy(cacheBudget = budget)
        persist()
    }

    fun setOnlineLyricsMatchingEnabled(enabled: Boolean) {
        store.edit().putBoolean(ONLINE_LYRICS_MATCHING, enabled).apply()
        _state.value = _state.value.copy(onlineLyricsMatchingEnabled = enabled)
        persist()
    }

    private fun persist() {
        val currentNamespace = namespace ?: return
        val current = _state.value
        scope.launch {
            localStore.saveSettings(
                currentNamespace,
                current.playerStyle.name,
                current.cacheBudget.name,
                current.onlineLyricsMatchingEnabled,
            )
        }
    }

    private fun read() = AppPreferencesState(
        playerStyle = store.getString(PLAYER_STYLE, null)?.let { runCatching { PlayerStyle.valueOf(it) }.getOrNull() }
            ?: PlayerStyle.Poster,
        cacheBudget = store.getString(CACHE_BUDGET, null)?.let { runCatching { CacheBudget.valueOf(it) }.getOrNull() }
            ?: CacheBudget.Default,
        onlineLyricsMatchingEnabled = store.getBoolean(ONLINE_LYRICS_MATCHING, true),
    )

    private companion object {
        const val PLAYER_STYLE = "player_style"
        const val CACHE_BUDGET = "cache_budget"
        const val ONLINE_LYRICS_MATCHING = "online_lyrics_matching"
        const val MIGRATED_NAMESPACE = "room_migrated_namespace"
        const val BACKGROUND_BACK_EXIT = "background_back_exit"
        const val THEME = "app_theme"
        const val UI_SCALE = "ui_scale"
        const val SEARCH_HISTORY_PREFIX = "search_history_"
        private const val HOME_DECK_PREFIX = "home_deck_"
        private const val DECK_SEPARATOR = ""
        const val SEARCH_HISTORY_SEPARATOR = ""
        const val MAX_SEARCH_HISTORY = 5
        const val MAX_SEARCH_HISTORY_LENGTH = 30
    }
}

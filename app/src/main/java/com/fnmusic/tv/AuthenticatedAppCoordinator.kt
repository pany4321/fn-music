package com.fnmusic.tv

import android.app.Application
import android.content.Intent
import com.fnmusic.tv.core.data.preferences.AppPreferences
import com.fnmusic.tv.core.data.repository.LoginDraft
import com.fnmusic.tv.core.data.repository.LoginHistoryEntry
import com.fnmusic.tv.core.data.repository.MusicRepository
import com.fnmusic.tv.core.data.repository.SessionRepository
import com.fnmusic.tv.core.data.repository.ServerProbe
import com.fnmusic.tv.core.data.repository.SourceTestResult
import com.fnmusic.tv.core.data.repository.SessionState
import com.fnmusic.tv.core.model.AppError
import com.fnmusic.tv.core.model.ServerKind
import com.fnmusic.tv.core.playback.PlaybackController
import com.fnmusic.tv.core.playback.PlaybackService
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal interface AuthenticatedAppActions {
    /** 登录页用：识别地址对应哪种后端（Jellyfin 命中 Public Info；其余按飞牛）。 */
    suspend fun probeServer(input: String, useHttps: Boolean): ServerProbe?
    /** 当前正在使用的音乐源档案 id（"我的"/设置里的源列表用它标记"当前"）。 */
    fun activeSourceId(): String?
    /** 测试一个已保存的音乐源是否可用（连接 + 凭据校验，且不改动当前会话）。 */
    suspend fun testSource(profileId: String): SourceTestResult
    /** 已保存音乐源的表单草稿：列表点一条后用它把类型/地址/账号/安全码带进「连接音乐源」。 */
    fun sourceDraft(profileId: String): LoginDraft?
    suspend fun verifyCurrentSession()
    suspend fun retrySessionRestore()
    suspend fun showLogin()
    suspend fun switchAccount()
    /** 连接/切换成功后返回服务器显示名（用于"已连接：X"提示）。 */
    suspend fun switchAccountTo(
        server: String,
        useHttps: Boolean,
        username: String,
        password: CharArray,
        remember: Boolean,
        accessCode: CharArray,
        kind: ServerKind?,
    ): String
    suspend fun switchAccountWithHistory(
        profileId: String,
        accessCode: CharArray?,
        remember: Boolean,
    ): String
    suspend fun savedLoginEntries(): List<LoginHistoryEntry>
    suspend fun deleteSavedLoginEntry(profileId: String)
    suspend fun clearSavedLoginEntries()
    suspend fun clearAllEvictableCaches()
    suspend fun retryPlaybackConnection(): Boolean
    suspend fun shutdownForExit()
}

internal class AuthenticatedAppCoordinator(
    private val application: Application,
    private val sessionRepository: SessionRepository,
    private val musicRepository: MusicRepository,
    private val appPreferences: AppPreferences,
    private val playbackController: PlaybackController,
    private val artworkBitmapCache: ArtworkBitmapCache,
    private val nowPlayingPresenter: NowPlayingPresenter,
    private val applicationScope: CoroutineScope,
    private val networkRestoreMonitor: NetworkRestoreMonitor,
) : AuthenticatedAppActions {
    private val started = AtomicBoolean(false)
    private val accountSwitchInProgress = AtomicBoolean(false)
    private val restoreMutex = Mutex()
    private var restoreJob: Job? = null

    fun start() {
        if (!started.compareAndSet(false, true)) return
        networkRestoreMonitor.register {
            applicationScope.launch {
                if (shouldRetrySessionOnNetworkAvailable(sessionRepository.state.value)) {
                    retrySessionRestore()
                }
            }
        }
        playbackController.connect()
        nowPlayingPresenter.start()
        applicationScope.launch {
            var boundNamespace: String? = null
            sessionRepository.state.collectLatest { state ->
                when (state) {
                    is SessionState.SignedIn -> {
                        val namespace = sessionRepository.cacheNamespace()
                        if (boundNamespace != namespace) {
                            artworkBitmapCache.clear()
                            musicRepository.clearFavoriteState()
                            appPreferences.bindNamespace(namespace)
                            musicRepository.applyArtworkBudget()
                            boundNamespace = namespace
                        }
                        if (!accountSwitchInProgress.get()) {
                            playbackController.configure(sessionRepository.playbackAuth())
                        }
                    }

                    is SessionState.SignedOut -> {
                        val departingNamespace = boundNamespace
                        boundNamespace = null
                        artworkBitmapCache.clear()
                        musicRepository.clearFavoriteState()
                        if (state.error == AppError.Unauthenticated || state.error == AppError.AccountDisabled) {
                            clearInvalidatedPlaybackSession(
                                departingNamespace = departingNamespace,
                                clearPlaybackSession = playbackController::clearSessionDurably,
                                invalidateNamespace = { namespace ->
                                    musicRepository.invalidateNamespace(namespace, includeEssential = true)
                                },
                                clearArtwork = musicRepository::clearArtwork,
                            )
                        }
                    }

                    SessionState.Loading, is SessionState.Recovering -> Unit
                }
            }
        }
        launchSessionRestore()
    }

    override suspend fun probeServer(input: String, useHttps: Boolean): ServerProbe? =
        sessionRepository.probeServer(input, useHttps)

    override fun activeSourceId(): String? = sessionRepository.activeProfileId

    override suspend fun verifyCurrentSession() {
        sessionRepository.verifyCurrentSession()
    }

    override suspend fun retrySessionRestore() {
        restoreMutex.withLock {
            restoreJob?.cancelAndJoin()
            launchSessionRestore()
        }
    }

    override suspend fun showLogin() {
        restoreMutex.withLock {
            restoreJob?.cancelAndJoin()
            sessionRepository.showLogin()
        }
    }

    override suspend fun switchAccount() {
        switchAuthenticatedAccount(
            clearPlaybackSession = playbackController::clearSessionDurably,
            clearArtwork = {
                artworkBitmapCache.clear()
                musicRepository.clearArtwork()
            },
            clearLocalNamespace = { musicRepository.clearLocalNamespace(includeEssential = false) },
            logout = sessionRepository::logout,
        )
    }

    override suspend fun savedLoginEntries(): List<LoginHistoryEntry> = sessionRepository.savedLoginEntries()

    override suspend fun testSource(profileId: String): SourceTestResult =
        sessionRepository.testSource(profileId)

    override fun sourceDraft(profileId: String): LoginDraft? = sessionRepository.loginDraft(profileId)

    override suspend fun deleteSavedLoginEntry(profileId: String) {
        sessionRepository.deleteLoginHistory(profileId)
    }

    override suspend fun clearSavedLoginEntries() {
        sessionRepository.clearLoginHistory()
    }

    /**
     * 应用内“切换账号”：先完成新账号登录，失败时旧会话与播放完全不受影响；
     * 成功后再清理旧账号的播放会话与本地缓存（按切换前的命名空间精确清理）。
     */
    override suspend fun switchAccountTo(
        server: String,
        useHttps: Boolean,
        username: String,
        password: CharArray,
        remember: Boolean,
        accessCode: CharArray,
        kind: ServerKind?,
    ): String {
        val departingNamespace = runCatching { sessionRepository.cacheNamespace() }.getOrNull()
        accountSwitchInProgress.set(true)
        try {
            // kind 一定要带上：用户在"音乐源"里显式选的类型不能退化成自动探测。
            sessionRepository.login(server, useHttps, username, password, remember, accessCode, kind)
            completeAccountSwitch(departingNamespace)
            return connectedServerName()
        } finally {
            accountSwitchInProgress.set(false)
        }
    }

    override suspend fun switchAccountWithHistory(
        profileId: String,
        accessCode: CharArray?,
        remember: Boolean,
    ): String {
        val departingNamespace = runCatching { sessionRepository.cacheNamespace() }.getOrNull()
        accountSwitchInProgress.set(true)
        try {
            sessionRepository.loginWithHistory(profileId, accessCode, remember)
            completeAccountSwitch(departingNamespace)
            return connectedServerName()
        } finally {
            accountSwitchInProgress.set(false)
        }
    }

    private fun connectedServerName(): String =
        (sessionRepository.state.value as? SessionState.SignedIn)?.server?.name.orEmpty()

    private suspend fun completeAccountSwitch(departingNamespace: String?) {
        runCatching { playbackController.clearSessionDurably(expectedNamespace = departingNamespace) }
        artworkBitmapCache.clear()
        val currentNamespace = runCatching { sessionRepository.cacheNamespace() }.getOrNull()
        departingNamespace
            ?.takeIf { it != currentNamespace }
            ?.let { namespace ->
                runCatching { musicRepository.invalidateNamespace(namespace, includeEssential = false) }
            }
        if (sessionRepository.state.value is SessionState.SignedIn) {
            playbackController.configure(sessionRepository.playbackAuth())
        }
        nowPlayingPresenter.refreshCurrentPresentation()
    }

    override suspend fun clearAllEvictableCaches() {
        artworkBitmapCache.clear()
        musicRepository.clearAllEvictableCaches()
        nowPlayingPresenter.refreshCurrentPresentation()
    }

    /**
     * Recovery path for network-failed playback on car units: re-run server
     * discovery (direct LAN → public → relay), then prepare/play — the service
     * rebases stale queue URIs onto the new origin at open time.
     */
    override suspend fun retryPlaybackConnection(): Boolean {
        val rehomed = sessionRepository.rehomeConnection()
        if (!rehomed) return false
        playbackController.retryAfterConnectionChange(sessionRepository.playbackAuth())
        return true
    }

    override suspend fun shutdownForExit() = withContext(NonCancellable) {
        try {
            playbackController.stopForAppExit()
        } finally {
            application.stopService(Intent(application, PlaybackService::class.java))
        }
    }

    private fun launchSessionRestore() {
        restoreJob = applicationScope.launch { sessionRepository.restore() }
    }
}

internal suspend fun switchAuthenticatedAccount(
    clearPlaybackSession: suspend () -> Unit,
    clearArtwork: suspend () -> Unit,
    clearLocalNamespace: suspend () -> Unit,
    logout: suspend () -> Unit,
) {
    runCatching { clearPlaybackSession() }
    clearArtwork()
    clearLocalNamespace()
    logout()
}

internal suspend fun clearInvalidatedPlaybackSession(
    departingNamespace: String?,
    clearPlaybackSession: suspend () -> Unit,
    invalidateNamespace: suspend (String) -> Unit,
    clearArtwork: suspend () -> Unit,
) = withContext(NonCancellable) {
    clearPlaybackSession()
    if (departingNamespace == null) clearArtwork() else invalidateNamespace(departingNamespace)
}

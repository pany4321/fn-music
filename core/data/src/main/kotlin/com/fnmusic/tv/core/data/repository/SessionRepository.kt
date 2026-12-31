package com.fnmusic.tv.core.data.repository

import android.content.Context
import com.fnmusic.tv.core.data.api.PasswordHash
import com.fnmusic.tv.core.data.api.TrimMusicApi
import com.fnmusic.tv.core.data.backend.JellyfinApi
import com.fnmusic.tv.core.data.api.isRetryableRequestFailure
import com.fnmusic.tv.core.data.security.SecureSessionPayload
import com.fnmusic.tv.core.data.security.SecureSessionRead
import com.fnmusic.tv.core.data.security.SecureTokenStore
import com.fnmusic.tv.core.data.security.StoredLoginProfile
import com.fnmusic.tv.core.data.security.TokenStore
import com.fnmusic.tv.core.data.server.ConnectRequest
import com.fnmusic.tv.core.data.server.ConnectionAccess
import com.fnmusic.tv.core.data.server.ConnectionResolver
import com.fnmusic.tv.core.data.server.FnOsConnector
import com.fnmusic.tv.core.data.server.JellyfinConnector
import com.fnmusic.tv.core.data.server.ServerConnection
import com.fnmusic.tv.core.data.server.ServerConnector
import com.fnmusic.tv.core.data.server.ServerLoginResult
import com.fnmusic.tv.core.data.server.ServerUrlNormalizer
import com.fnmusic.tv.core.model.AppError
import com.fnmusic.tv.core.model.AppException
import com.fnmusic.tv.core.model.PlaybackAuth
import com.fnmusic.tv.core.model.ServerIdentity
import com.fnmusic.tv.core.model.ServerKind
import com.fnmusic.tv.core.model.User
import java.io.IOException
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient

data class LoginHistoryEntry(
    val id: String,
    val server: String,
    val username: String,
    val useHttps: Boolean,
    val kind: ServerKind = ServerKind.FnOs,
    /** 服务器自报名（空则 UI 退回用地址显示）。 */
    val serverName: String? = null,
)

/** Remembered playback credentials for media-button resume; read-only projection. */
data class PersistedPlaybackAuth(
    val headers: Map<String, String>,
)

data class LoginDraft(
    val profileId: String,
    val server: String,
    val username: String,
    val useHttps: Boolean,
    val accessCode: String,
    val hasSavedPassword: Boolean = true,
    val kind: ServerKind = ServerKind.FnOs,
)

/** 登录页识别结果：地址对应哪种后端，以及能免登录拿到的身份（Jellyfin 有，飞牛要登录后才知道）。 */
data class ServerProbe(val kind: ServerKind, val identity: ServerIdentity? = null)

/** 当前 Jellyfin 会话的客户端与用户 id（构造 `JellyfinMusicBackend` 用）。 */
internal class JellyfinSession(val api: JellyfinApi, val userId: String)

/** 音乐源连通性测试的结果（音乐源列表的"测试"按钮）。所有分支都不改动当前会话。 */
sealed interface SourceTestResult {
    /**
     * 地址可达、后端类型匹配、凭据可用。
     * [renewedCredentials] = 存的访问令牌已过期，但用保存的密码哈希免密重登成功。
     */
    data class Ok(val elapsedMillis: Long, val renewedCredentials: Boolean = false) : SourceTestResult

    /** 服务器与类型都对得上，但保存的凭据失效了（需要重新输一次密码）。 */
    data class CredentialsExpired(val elapsedMillis: Long) : SourceTestResult

    /** 连不上 / 不是这种后端 / 地址或安全码不对，具体原因在 [error]。 */
    data class Failed(val error: AppError, val elapsedMillis: Long) : SourceTestResult
}

sealed interface SessionState {
    data object Loading : SessionState
    data class Recovering(
        val server: String,
        val username: String?,
        val attempt: Int,
        val error: AppError,
    ) : SessionState
    data class SignedOut(
        val savedServer: String = "",
        val recentServers: List<String> = emptyList(),
        val loginHistory: List<LoginHistoryEntry> = emptyList(),
        val selectedProfileId: String? = null,
        val error: AppError? = null,
    ) : SessionState
    data class SignedIn(val server: ServerIdentity, val user: User) : SessionState {
        val kind: ServerKind get() = server.kind
    }
}

class SessionRepository internal constructor(
    context: Context,
    private val tokenStore: TokenStore,
    private val clientFactory: () -> OkHttpClient,
    private val clock: () -> Long = System::currentTimeMillis,
    private val retryDelaysMillis: LongArray = DEFAULT_RETRY_DELAYS,
) {
    constructor(context: Context) : this(context, SecureTokenStore(context), TrimMusicApi::client)

    private val preferences = context.getSharedPreferences("session", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow<SessionState>(SessionState.Loading)
    val state: StateFlow<SessionState> = _state.asStateFlow()
    private var memoryToken: String? = null
    private var memoryAccessCode: String? = null
    private var memoryProfileId: String? = null
    private var rememberedCredentialsLoaded = false
    private var secureSessionUnreadable = false
    @Volatile private var securePayload = SecureSessionPayload()
    private var connectionAccess = ConnectionAccess()
    private var connection: ServerConnection? = null

    /**
     * 与具体服务器形态相关的一切（地址解析、安全码、FNID 中继、登录、播放请求头）都在
     * connector 里；按会话/探测结果选用哪一份。
     */
    private val fnOsConnector: ServerConnector = FnOsConnector(clientFactory) { memoryToken }

    private fun connectorFor(kind: ServerKind): ServerConnector = when (kind) {
        ServerKind.FnOs -> fnOsConnector
        ServerKind.Jellyfin -> jellyfinConnector
    }

    /** 当前会话的后端类型（未登录时按默认飞牛解释旧档案）。 */
    val serverKind: ServerKind get() = connection?.kind ?: activeProfile()?.serverKind ?: ServerKind.FnOs

    private val probeCache = java.util.Collections.synchronizedMap(
        object : LinkedHashMap<String, ServerProbe>(16, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ServerProbe>?): Boolean =
                size > 64
        },
    )
    private val authVerification = Mutex()
    private val credentialsMutex = Mutex()

    val savedServer: String get() = preferences.getString(SERVER, "").orEmpty()

    /** 当前激活源的档案 id（源列表用它标记"当前"；未登录时为 null）。 */
    val activeProfileId: String? get() = memoryProfileId
    val recentServers: List<String>
        get() = (0 until MAX_LOGIN_HISTORY).mapNotNull { index ->
            preferences.getString("$RECENT_SERVER_PREFIX$index", null)
        }
    val deviceId: String by lazy {
        preferences.getString(DEVICE, null) ?: UUID.randomUUID().toString().also {
            preferences.edit().putString(DEVICE, it).apply()
        }
    }

    // deviceId 初始化之后再建（Jellyfin 的设备标识要带进 Client 头）。
    private val jellyfinConnector: ServerConnector by lazy {
        JellyfinConnector(clientFactory, { memoryToken }, deviceId)
    }

    suspend fun restore() {
        loadRememberedCredentials()
        val profile = activeProfile()
        val targetServer = profile?.server ?: savedServer
        if (targetServer.isBlank() || (memoryToken == null && profile == null)) {
            _state.value = signedOut(
                error = AppError.Unknown("secure_session_unreadable").takeIf { secureSessionUnreadable },
            )
            return
        }

        var attempt = 1
        while (true) {
            try {
                restoreAttempt(targetServer, profile)
                return
            } catch (cause: CancellationException) {
                throw cause
            } catch (cause: Exception) {
                connection = null
                val error = (cause as? AppException)?.error ?: AppError.Unknown()
                if (!cause.isRetryableRestoreFailure()) {
                    if (error == AppError.Unauthenticated || error == AppError.AccountDisabled) {
                        clearCurrentToken()
                    }
                    _state.value = signedOut(error, profile?.id)
                    return
                }
                _state.value = SessionState.Recovering(
                    server = ServerUrlNormalizer.editableInput(targetServer, false).address,
                    username = profile?.username,
                    attempt = attempt,
                    error = error,
                )
                delay(retryDelaysMillis[(attempt - 1).coerceAtMost(retryDelaysMillis.lastIndex)])
                attempt += 1
            }
        }
    }

    /**
     * 登录页用：识别地址对应哪种后端。命中 Jellyfin 的 `/System/Info/Public` 即 Jellyfin，
     * 否则（含 FNID、探测失败）按飞牛处理——飞牛是兜底分支，不需要额外探测。
     */
    suspend fun probeServer(serverInput: String, useHttps: Boolean): ServerProbe? {
        val input = serverInput.trim()
        if (input.isEmpty() || ConnectionResolver.isFnId(input)) return ServerProbe(ServerKind.FnOs)
        // 只缓存**正向**的 Jellyfin 识别；"探测失败 → 猜是飞牛"的结果绝不缓存——
        // 一次网络抖动（探测 3s 超时）就会把错误提示钉死整个会话。
        val cacheKey = "$useHttps|$input"
        probeCache[cacheKey]?.let { return it }
        val identity = try {
            jellyfinConnector.probe(input, useHttps)
        } catch (cause: AppException) {
            // 网络层失败（超时/连不上）：类型无法判断，返回 null 让 UI 不提示
            return null
        }
        return if (identity == null) {
            // 可达但不是 Jellyfin：这才是"其实地址填的是飞牛"的正向证据
            ServerProbe(ServerKind.FnOs)
        } else {
            ServerProbe(ServerKind.Jellyfin, identity).also { probeCache[cacheKey] = it }
        }
    }

    suspend fun login(
        serverInput: String,
        useHttps: Boolean,
        username: String,
        password: CharArray,
        remember: Boolean,
        accessCode: CharArray = charArrayOf(),
        /** 用户在"添加音乐源"里选好的类型；null 表示让后端自己探测。 */
        kind: ServerKind? = null,
    ) {
        try {
            loadRememberedCredentials()
            val probe = kind?.let { ServerProbe(it) } ?: probeServer(serverInput, useHttps)
                ?: throw AppException(AppError.NetworkUnavailable)
            // 明文只在这一次登录里用得到：飞牛会用它的 SHA-256（记住密码后可免密重登），
            // Jellyfin 服务端只认明文，所以那边不留哈希（免密续期只能靠令牌）。
            val plaintext = password.concatToString()
            loginWithCredential(
                kind = probe.kind,
                serverInput = serverInput,
                useHttps = useHttps,
                username = username,
                password = plaintext,
                savedHash = PasswordHash.fromPlaintext(password).takeIf { probe.kind == ServerKind.FnOs },
                remember = remember,
                accessCode = accessCode.concatToString(),
            )
        } finally {
            password.fill('\u0000')
            accessCode.fill('\u0000')
        }
    }

    suspend fun loginWithHistory(
        profileId: String,
        accessCode: CharArray? = null,
        remember: Boolean = true,
    ) {
        try {
            loadRememberedCredentials()
            val profile = securePayload.profiles.firstOrNull { it.id == profileId }
                ?: throw AppException(AppError.Unauthenticated)
            loginWithCredential(
                kind = profile.serverKind,
                serverInput = profile.server,
                useHttps = false,
                username = profile.username,
                password = null,
                savedHash = PasswordHash.parse(profile.passwordSha256),
                savedToken = profile.userToken,
                remember = remember,
                accessCode = accessCode?.concatToString() ?: profile.accessCode.orEmpty(),
                restoredRelayMode = profile.relayMode,
                existingProfileId = profile.id,
            )
        } catch (cause: CancellationException) {
            throw cause
        } catch (cause: Exception) {
            val error = (cause as? AppException)?.error ?: AppError.Unknown()
            _state.value = signedOut(error, profileId)
            throw cause
        } finally {
            accessCode?.fill('\u0000')
        }
    }

    fun loginDraft(profileId: String): LoginDraft? {
        val profile = securePayload.profiles.firstOrNull { it.id == profileId } ?: return null
        val editable = ServerUrlNormalizer.editableInput(profile.server, false)
        return LoginDraft(
            profileId = profile.id,
            server = editable.address,
            username = profile.username,
            useHttps = editable.useHttps,
            accessCode = profile.accessCode.orEmpty(),
            // hasSavedPassword 的实际语义是"不输密码也能连上"：
            //   飞牛 —— 保存了密码哈希，可免密重登；
            //   Jellyfin —— 服务端只认明文、没有哈希，但保存了访问令牌，续期走令牌。
            // 两者都算，否则 Jellyfin 用户"从列表带入表单"后必须重新输一次密码才能点连接。
            hasSavedPassword = PasswordHash.parse(profile.passwordSha256) != null ||
                !profile.userToken.isNullOrBlank(),
            kind = profile.serverKind,
        )
    }

    suspend fun deleteLoginHistory(profileId: String) {
        val signedIn = _state.value is SessionState.SignedIn
        updateSecurePayload { payload ->
            val profiles = payload.profiles.filterNot { it.id == profileId }
            payload.copy(
                activeProfileId = payload.activeProfileId.takeUnless { it == profileId },
                profiles = profiles,
            )
        }
        if (memoryProfileId == profileId && !signedIn) {
            memoryProfileId = null
            memoryToken = null
            memoryAccessCode = null
        }
        if (!signedIn) _state.value = signedOut(selectedProfileId = securePayload.activeProfileId)
    }

    suspend fun clearLoginHistory() {
        val signedIn = _state.value is SessionState.SignedIn
        updateSecurePayload { SecureSessionPayload() }
        preferences.edit().apply {
            remove(SERVER)
            remove(RELAY_MODE)
            repeat(MAX_LOGIN_HISTORY) { remove("$RECENT_SERVER_PREFIX$it") }
        }.apply()
        if (!signedIn) {
            memoryProfileId = null
            memoryToken = null
            memoryAccessCode = null
        }
        if (!signedIn) _state.value = signedOut()
    }

    fun showLogin() {
        connection = null
        _state.value = signedOut(selectedProfileId = memoryProfileId)
    }

    suspend fun logout() {
        try {
            connection?.let { connectorFor(it.kind).logout(it) }
        } finally {
            clearCurrentToken()
            connection = null
            _state.value = signedOut(selectedProfileId = memoryProfileId)
        }
    }

    /**
     * 播放器要用的会话材料：地址、请求头（由 connector 按后端组装）、缓存命名空间
     * 与重挂判定的路径前缀。
     */
    fun playbackAuth(): PlaybackAuth {
        val current = requireSignedIn()
        val token = memoryToken ?: throw AppException(AppError.Unauthenticated)
        val connector = connectorFor(current.kind)
        return PlaybackAuth(
            apiBase = current.apiBase,
            headers = connector.playbackHeaders(
                token = token,
                encodedAccessCode = connectionAccess.encodedAccessCode,
                relayMode = connectionAccess.relayMode,
            ),
            cacheNamespace = cacheNamespace(),
            streamPathPrefix = connector.streamPathPrefix,
        )
    }

    private fun requireSignedIn(): ServerConnection =
        connection ?: throw AppException(AppError.Unauthenticated)

    internal fun requireApi(): TrimMusicApi = (connection as? ServerConnection.FnOs)?.api
        ?: throw AppException(AppError.Unauthenticated)

    /** Jellyfin 会话的客户端与用户 id（构造 `JellyfinMusicBackend`）。 */
    internal fun requireJellyfinSession(): JellyfinSession {
        val current = connection as? ServerConnection.Jellyfin
            ?: throw AppException(AppError.Unauthenticated)
        return JellyfinSession(current.api, current.userId)
    }

    /** 后端调用遇到未认证/账号停用时通知会话（飞牛与 Jellyfin 共用同一套反应）。 */
    internal suspend fun reportRequestFailure(error: AppError) {
        when (error) {
            AppError.AccountDisabled -> invalidateSession(AppError.AccountDisabled)
            AppError.Unauthenticated -> verifyCurrentSession()
            else -> Unit
        }
    }

    /**
     * 连接换代计数：每次 `completeSignIn`（登录、会话恢复、rehome 换地址）都会 +1。
     * `SessionBackends` 用它参与 memo 键 —— rehome 只换地址、guid 不变，没有这个计数
     * 时 memo 会继续返回绑着旧 origin 的 Jellyfin 后端（"能放歌但界面全挂"的根因）。
     */
    val connectionRevision: Long
        get() = connectionRevisionField

    @Volatile
    private var connectionRevisionField: Long = 0

    fun cacheNamespace(): String {
        val current = _state.value as? SessionState.SignedIn ?: throw AppException(AppError.Unauthenticated)
        return "${current.server.guid.value}:${current.user.guid.value}"
    }

    /** 已保存账号列表，供应用内“切换账号”界面使用（与 SignedOut 状态同源）。 */
    suspend fun savedLoginEntries(): List<LoginHistoryEntry> {
        loadRememberedCredentials()
        return securePayload.profiles.map { profile ->
            val editable = ServerUrlNormalizer.editableInput(profile.server, false)
            LoginHistoryEntry(
                id = profile.id,
                server = editable.address,
                username = profile.username,
                useHttps = editable.useHttps,
                kind = profile.serverKind,
                serverName = profile.serverName,
            )
        }
    }

    internal suspend fun <T> authenticated(block: suspend (TrimMusicApi) -> T): T {
        val current = requireApi()
        return try {
            block(current)
        } catch (cause: AppException) {
            when (cause.error) {
                AppError.AccountDisabled -> invalidateSession(AppError.AccountDisabled)
                AppError.Unauthenticated -> verifyCurrentSession()
                else -> Unit
            }
            throw cause
        }
    }

    suspend fun verifyCurrentSession(): Boolean {
        val current = connection ?: return false
        return verifyCurrentSession(current)
    }

    /**
     * 测试一个**已保存**的音乐源是否还能用：地址可达 + 后端类型对得上 + 凭据有效。
     *
     * 和"切换"最大的区别是它**完全不碰当前会话**：用该源自己的令牌临时造一套 connector 与 API，
     * 令牌过期时（飞牛）再用保存的密码哈希复验一次，但结果只回报状态、不写回任何存储。
     */
    suspend fun testSource(
        profileId: String,
        timeoutMillis: Long = TEST_TIMEOUT_MILLIS,
    ): SourceTestResult {
        loadRememberedCredentials()
        val profile = securePayload.profiles.firstOrNull { it.id == profileId }
            ?: return SourceTestResult.Failed(AppError.Unauthenticated, elapsedMillis = 0)
        val startedAt = System.nanoTime()
        fun elapsed(): Long = (System.nanoTime() - startedAt) / 1_000_000
        val kind = profile.serverKind
        val token = profile.userToken?.takeIf(String::isNotBlank)
        try {
            return withTimeout(timeoutMillis) {
                val connector = testConnector(kind, token)
                val connection = connector.connect(
                    ConnectRequest(
                        input = profile.server,
                        useHttps = false,
                        accessCode = profile.accessCode.orEmpty(),
                        relayMode = profile.relayMode,
                    ),
                )
                try {
                    connector.me(connection)
                    SourceTestResult.Ok(elapsed())
                } catch (cause: AppException) {
                    when (cause.error) {
                        AppError.Unauthenticated, AppError.AccountDisabled -> {
                            // 令牌废了不代表源废了：飞牛还能用保存的密码哈希免密重登一次。
                            val renewed = kind == ServerKind.FnOs && connector.reLogin(
                                connection = connection,
                                username = profile.username,
                                savedHash = PasswordHash.parse(profile.passwordSha256),
                                deviceId = deviceId,
                            ) != null
                            if (renewed) {
                                SourceTestResult.Ok(elapsed(), renewedCredentials = true)
                            } else {
                                SourceTestResult.CredentialsExpired(elapsed())
                            }
                        }

                        else -> SourceTestResult.Failed(cause.error, elapsed())
                    }
                }
            }
        } catch (cause: TimeoutCancellationException) {
            return SourceTestResult.Failed(AppError.NetworkUnavailable, elapsed())
        } catch (cause: CancellationException) {
            throw cause
        } catch (cause: AppException) {
            // connect 阶段就失败：地址不通、不是这种后端、安全码不对都在这条路径上。
            return if (cause.error == AppError.Unauthenticated || cause.error == AppError.AccountDisabled) {
                SourceTestResult.CredentialsExpired(elapsed())
            } else {
                SourceTestResult.Failed(cause.error, elapsed())
            }
        } catch (cause: Exception) {
            return SourceTestResult.Failed(AppError.Unknown(), elapsed())
        }
    }

    /** 测试用的 connector：令牌换成"那个源自己的"，因此不会牵动 [memoryToken]。 */
    private fun testConnector(kind: ServerKind, token: String?): ServerConnector = when (kind) {
        ServerKind.FnOs -> FnOsConnector(::testClient) { token }
        ServerKind.Jellyfin -> JellyfinConnector(::testClient, { token }, deviceId)
    }

    /** 测试用 client：短超时——点"测试"不该让用户干等十几秒。 */
    private fun testClient(): OkHttpClient = clientFactory().newBuilder()
        .connectTimeout(TEST_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)
        .readTimeout(TEST_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)
        .writeTimeout(TEST_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)
        .build()

    /**
     * Re-runs server discovery for the signed-in account and rebinds the API
     * connection (and, via the coordinator, playback credentials) to a reachable
     * candidate — the car scenario of switching from a home LAN IP onto the
     * relay. Returns false, without disturbing the current binding, when the
     * session is not signed in or no candidate is reachable.
     */
    suspend fun rehomeConnection(): Boolean {
        if (_state.value !is SessionState.SignedIn) return false
        loadRememberedCredentials()
        val profile = activeProfile()
        val targetServer = profile?.fnId?.takeIf(String::isNotBlank) ?: profile?.server ?: savedServer
        if (targetServer.isBlank()) return false
        val rediscover = profile?.fnId?.isNotBlank() == true || ConnectionResolver.isFnId(targetServer)
        return try {
            val connector = connectorFor(profile?.serverKind ?: ServerKind.FnOs)
            val accessCode = profile?.accessCode.orEmpty().ifBlank { memoryAccessCode.orEmpty() }
            val connected = connector.connect(
                ConnectRequest(
                    input = targetServer,
                    useHttps = false,
                    accessCode = accessCode,
                    relayMode = if (rediscover) null else (profile?.relayMode ?: savedRelayMode),
                ),
            )
            val token = memoryToken
            if (token != null) {
                try {
                    val user = connector.me(connected, token)
                    completeSignIn(connected, user)
                    return true
                } catch (cause: AppException) {
                    if (cause.error != AppError.Unauthenticated || profile == null) return false
                }
            }
            val savedProfile = profile ?: return false
            // Do not clear current token/binding before re-login succeeds.
            val result = connector.reLogin(
                connection = connected,
                username = savedProfile.username,
                savedHash = PasswordHash.parse(savedProfile.passwordSha256),
                deviceId = deviceId,
            ) ?: return false
            memoryToken = result.token
            memoryAccessCode = savedProfile.accessCode
            memoryProfileId = savedProfile.id
            persistProfile(savedProfile.copy(userToken = result.token, lastUsedAt = clock()), makeActive = true)
            completeSignIn(result.connection, result.user)
            true
        } catch (cause: CancellationException) {
            throw cause
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Best-effort persisted playback credentials for cold-start media-button
     * resume. Reads encrypted storage at most once and never changes session state.
     */
    suspend fun persistedPlaybackAuth(): PersistedPlaybackAuth? {
        loadRememberedCredentials()
        val token = memoryToken ?: return null
        val profile = activeProfile()
        val accessCodeHeader = connectionAccess.encodedAccessCode
            ?: profile?.accessCode?.takeIf(String::isNotBlank)?.let { code ->
                ConnectionAccess.from(code, relayMode = false).encodedAccessCode
            }
        val relayMode = profile?.relayMode ?: savedRelayMode
        val kind = profile?.serverKind ?: ServerKind.FnOs
        return PersistedPlaybackAuth(
            headers = connectorFor(kind).playbackHeaders(token, accessCodeHeader, relayMode),
        )
    }

    private suspend fun verifyCurrentSession(candidate: ServerConnection): Boolean = authVerification.withLock {
        if (connection !== candidate) return@withLock connection != null
        try {
            connectorFor(candidate.kind).me(candidate)
            true
        } catch (cause: AppException) {
            if (cause.error == AppError.Unauthenticated || cause.error == AppError.AccountDisabled) {
                invalidateSession(cause.error)
                false
            } else {
                true
            }
        }
    }

    private suspend fun restoreAttempt(targetServer: String, profile: StoredLoginProfile?) {
        val connector = connectorFor(profile?.serverKind ?: ServerKind.FnOs)
        val accessCode = profile?.accessCode.orEmpty().ifBlank { memoryAccessCode.orEmpty() }
        val connected = connector.connect(
            ConnectRequest(
                input = targetServer,
                useHttps = false,
                accessCode = accessCode,
                relayMode = profile?.relayMode ?: savedRelayMode,
            ),
        )
        val token = memoryToken
        if (token != null) {
            try {
                completeSignIn(connected, connector.me(connected))
                return
            } catch (cause: AppException) {
                if (cause.error != AppError.Unauthenticated || profile == null) throw cause
                clearCurrentToken()
            }
        }

        val savedProfile = profile ?: throw AppException(AppError.Unauthenticated)
        // 飞牛：用保存的密码哈希免密重登；Jellyfin：没有哈希可用（reLogin 返回 null）→ 要求重新登录。
        val result = connector.reLogin(
            connection = connected,
            username = savedProfile.username,
            savedHash = PasswordHash.parse(savedProfile.passwordSha256),
            deviceId = deviceId,
        ) ?: throw AppException(AppError.Unauthenticated)
        memoryToken = result.token
        memoryAccessCode = savedProfile.accessCode
        memoryProfileId = savedProfile.id
        persistProfile(savedProfile.copy(userToken = result.token, lastUsedAt = clock()), makeActive = true)
        completeSignIn(result.connection, result.user)
    }

    /**
     * 登录的唯一入口：[password] 是刚输入的明文（登录页），[savedHash]/[savedToken] 是历史账号的
     * 免密凭据（飞牛用哈希、Jellyfin 用令牌），两者都给不出就按未认证处理。
     */
    private suspend fun loginWithCredential(
        kind: ServerKind,
        serverInput: String,
        useHttps: Boolean,
        username: String,
        password: String?,
        savedHash: PasswordHash?,
        savedToken: String? = null,
        remember: Boolean,
        accessCode: String,
        restoredRelayMode: Boolean? = null,
        existingProfileId: String? = null,
    ) {
        val connector = connectorFor(kind)
        val connected = connector.connect(ConnectRequest(serverInput, useHttps, accessCode, restoredRelayMode))
        val result = if (password != null) {
            connector.login(connected, username, password, deviceId)
        } else {
            val reLoginResult = connector.reLogin(connected, username, savedHash, deviceId)
            reLoginResult ?: savedToken?.takeIf(String::isNotBlank)?.let { token ->
                // 令牌续期：把"目标源的令牌"显式传给 me()，**不动全局内存令牌**——
                // 切换瞬间旧会话的在飞请求还在跑，换全局令牌会让它们带错凭据、
                // 401 连锁把当前会话打成未登录（真机踩过）。
                try {
                    ServerLoginResult(token, connector.me(connected, token), connected)
                } catch (cause: CancellationException) {
                    throw cause
                } catch (cause: AppException) {
                    if (cause.error == AppError.Unauthenticated || cause.error == AppError.AccountDisabled) {
                        null
                    } else {
                        throw cause
                    }
                }
            } ?: throw AppException(AppError.Unauthenticated)
        }
        val canonicalServer = result.connection.persistentServer
        val relayMode = (result.connection as? ServerConnection.FnOs)?.access?.relayMode ?: false
        val matching = securePayload.profiles.firstOrNull {
            it.server == canonicalServer && it.username == username && it.serverKind == kind
        }
        if (remember) {
            val preservedFnId = serverInput.trim().takeIf(ConnectionResolver::isFnId)
                ?: matching?.fnId
            val profile = StoredLoginProfile(
                id = existingProfileId ?: matching?.id ?: UUID.randomUUID().toString(),
                server = canonicalServer,
                serverName = result.connection.identity.name.takeIf(String::isNotBlank),
                fnId = preservedFnId,
                relayMode = relayMode,
                username = username,
                // Jellyfin 服务端只认明文，哈希没法重放，所以那边留空（免密续期靠令牌）。
                passwordSha256 = savedHash?.encoded.orEmpty(),
                accessCode = accessCode.takeIf(String::isNotBlank),
                userToken = result.token,
                lastUsedAt = clock(),
                kind = StoredLoginProfile.kindId(kind),
            )
            persistProfile(profile, makeActive = true)
            clearLegacyCredentials()
            memoryProfileId = profile.id
        } else {
            memoryProfileId = null
            removeMatchingProfile(canonicalServer, username)
            clearLegacyCredentials()
        }
        recordServer(canonicalServer, relayMode)
        memoryToken = result.token
        memoryAccessCode = accessCode.takeIf(String::isNotBlank)
        rememberedCredentialsLoaded = true
        completeSignIn(result.connection, result.user)
    }

    private fun completeSignIn(connected: ServerConnection, user: User) {
        connection = connected
        connectionRevisionField += 1
        connectionAccess = (connected as? ServerConnection.FnOs)?.access ?: ConnectionAccess()
        _state.value = SessionState.SignedIn(connected.identity, user)
    }

    private suspend fun invalidateSession(error: AppError) {
        clearCurrentToken()
        connection = null
        _state.value = signedOut(error, memoryProfileId)
    }

    private suspend fun clearCurrentToken() {
        memoryToken = null
        connectionAccess = ConnectionAccess()
        val profileId = memoryProfileId
        if (profileId != null && securePayload.profiles.any { it.id == profileId }) {
            updateSecurePayload { payload ->
                payload.copy(profiles = payload.profiles.map { profile ->
                    if (profile.id == profileId) profile.copy(userToken = null) else profile
                })
            }
        } else {
            clearLegacyCredentials()
        }
    }

    private suspend fun persistProfile(profile: StoredLoginProfile, makeActive: Boolean) {
        updateSecurePayload { payload ->
            val profiles = (listOf(profile) + payload.profiles.filterNot { it.id == profile.id })
                .sortedByDescending(StoredLoginProfile::lastUsedAt)
                .take(MAX_LOGIN_HISTORY)
            payload.copy(
                activeProfileId = if (makeActive) profile.id else payload.activeProfileId,
                profiles = profiles,
            )
        }
    }

    private suspend fun removeMatchingProfile(server: String, username: String) {
        updateSecurePayload { payload ->
            val removedIds = payload.profiles.filter { it.server == server && it.username == username }.map { it.id }.toSet()
            payload.copy(
                activeProfileId = payload.activeProfileId.takeUnless(removedIds::contains),
                profiles = payload.profiles.filterNot { it.id in removedIds },
            )
        }
    }

    private suspend fun updateSecurePayload(
        transform: (SecureSessionPayload) -> SecureSessionPayload,
    ): SecureSessionPayload = credentialsMutex.withLock {
        val updated = transform(securePayload)
        withContext(Dispatchers.IO) {
            if (updated.profiles.isEmpty()) tokenStore.clearSession() else tokenStore.writeSession(updated)
        }
        securePayload = updated
        updated
    }

    private suspend fun clearLegacyCredentials() = withContext(Dispatchers.IO) {
        tokenStore.clear()
        tokenStore.clearAccessCode()
    }

    private fun recordServer(server: String, relayMode: Boolean) {
        val updated = (listOf(server) + recentServers).distinct().take(MAX_LOGIN_HISTORY)
        preferences.edit().apply {
            putString(SERVER, server)
            putBoolean(RELAY_MODE, relayMode)
            repeat(MAX_LOGIN_HISTORY) { remove("$RECENT_SERVER_PREFIX$it") }
            updated.forEachIndexed { index, value -> putString("$RECENT_SERVER_PREFIX$index", value) }
        }.apply()
    }

    private fun signedOut(
        error: AppError? = null,
        selectedProfileId: String? = securePayload.activeProfileId,
    ) = SessionState.SignedOut(
        savedServer = selectedProfileId?.let(::loginDraft)?.server ?: savedServer,
        recentServers = recentServers,
        loginHistory = securePayload.profiles.map { profile ->
            val editable = ServerUrlNormalizer.editableInput(profile.server, false)
            LoginHistoryEntry(
                id = profile.id,
                server = editable.address,
                username = profile.username,
                useHttps = editable.useHttps,
                kind = profile.serverKind,
                serverName = profile.serverName,
            )
        },
        selectedProfileId = selectedProfileId,
        error = error,
    )

    private suspend fun loadRememberedCredentials() = credentialsMutex.withLock {
        if (rememberedCredentialsLoaded) return@withLock
        val (session, legacyToken, legacyAccessCode) = withContext(Dispatchers.IO) {
            Triple(tokenStore.readSession(), tokenStore.read(), tokenStore.readAccessCode())
        }
        when (session) {
            SecureSessionRead.Missing -> Unit
            is SecureSessionRead.Ready -> securePayload = session.payload
            SecureSessionRead.Unreadable -> secureSessionUnreadable = true
        }
        val active = activeProfile()
        memoryProfileId = active?.id
        memoryToken = active?.userToken ?: legacyToken
        memoryAccessCode = active?.accessCode ?: legacyAccessCode
        rememberedCredentialsLoaded = true
    }

    private fun activeProfile(): StoredLoginProfile? = securePayload.activeProfileId?.let { activeId ->
        securePayload.profiles.firstOrNull { it.id == activeId }
    }

    private fun Throwable.isRetryableRestoreFailure(): Boolean {
        val exception = this as? AppException ?: return false
        if (exception.error != AppError.NetworkUnavailable) return false
        return exception.isRetryableRequestFailure || exception.cause is IOException
    }

    private companion object {
        const val SERVER = "server"
        const val DEVICE = "device_id"
        const val RELAY_MODE = "relay_mode"
        const val RECENT_SERVER_PREFIX = "recent_server_"
        const val MAX_LOGIN_HISTORY = 5

        /** "测试"按钮的总超时：局域网内一次连接 + 一次验身份，6 秒足够，超了就当连不上。 */
        const val TEST_TIMEOUT_MILLIS = 6_000L

        val DEFAULT_RETRY_DELAYS = longArrayOf(1_000, 2_000, 4_000, 8_000, 15_000, 30_000)
    }

    private val savedRelayMode: Boolean get() = preferences.getBoolean(RELAY_MODE, false)
}

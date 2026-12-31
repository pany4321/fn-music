package com.fnmusic.tv.core.data.server

import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.net.URI

data class NormalizedServer(
    val origin: HttpUrl,
    val apiBase: HttpUrl,
    val useHttps: Boolean,
) {
    fun resolveApi(relativePath: String): HttpUrl =
        apiBase.resolve(relativePath.removePrefix("/")) ?: error("Invalid API path")

    fun persistentApiBase(): String {
        val serializedHost = if (apiBase.host.contains(':')) "[${apiBase.host}]" else apiBase.host
        return "${apiBase.scheme}://$serializedHost:${apiBase.port}${apiBase.encodedPath}"
    }
}

data class EditableServerInput(val address: String, val useHttps: Boolean)

sealed interface ServerUrlResult {
    data class Valid(val server: NormalizedServer) : ServerUrlResult
    data class Invalid(val reason: Reason) : ServerUrlResult

    enum class Reason { Empty, UnsupportedScheme, Credentials, InvalidHost, QueryOrFragment }
}

object ServerUrlNormalizer {
    /**
     * 飞牛的接口前缀：地址规范化后所有接口都在 `/music/api/v1/` 下面，
     * 它同时也是播放重挂（rehoming）时要重写 URL 的路径范围。
     */
    const val API_PATH_PREFIX = "/music/api/v1/"

    /**
     * Collapses full-width characters that CJK phone/TV keyboards interleave into
     * addresses (ideographic/full-width stops, colon, slash, and full-width
     * alphanumerics) so `192。168。1。10` validates as `192.168.1.10`.
     */
    fun normalizeWide(input: String): String = buildString {
        for (character in input) when (character) {
            '。', '．', '｡' -> append('.')
            '：' -> append(':')
            '／' -> append('/')
            in '０'..'９' -> append(character - ('０' - '0'))
            in 'Ａ'..'Ｚ' -> append(character - ('Ａ' - 'A'))
            in 'ａ'..'ｚ' -> append(character - ('ａ' - 'a'))
            else -> append(character)
        }
    }

    fun editableInput(input: String, currentUseHttps: Boolean): EditableServerInput {
        val value = normalizeWide(input.trim())
        val scheme = Regex("^(https?)://", RegexOption.IGNORE_CASE).find(value)
        val useHttps = when (scheme?.groupValues?.get(1)?.lowercase()) {
            "https" -> true
            "http" -> false
            else -> currentUseHttps
        }
        var address = (if (scheme == null) value else value.substring(scheme.range.last + 1)).trimEnd('/')
        if (address.endsWith("/api/v1", ignoreCase = true)) address = address.dropLast(7).trimEnd('/')
        if (address.endsWith("/music", ignoreCase = true)) address = address.dropLast(6).trimEnd('/')
        // Explicit https:// keeps standard-port display semantics; 5667 applies
        // only to the bare-host + HTTPS-toggle path handled in normalize().
        val implicitPort = if (useHttps) HTTPS_PORT else DEFAULT_HTTP_PORT
        if (address.endsWith(":$implicitPort")) address = address.dropLast(implicitPort.toString().length + 1)
        return EditableServerInput(address, useHttps)
    }

    /** 输入里是否显式写了端口（Jellyfin 探测要不要补试默认端口时用得到）。 */
    fun hasExplicitPort(input: String): Boolean {
        val candidate = normalizeWide(input.trim())
        val withScheme = if (Regex("^[A-Za-z][A-Za-z0-9+.-]*://").containsMatchIn(candidate)) {
            candidate
        } else {
            "http://$candidate"
        }
        return runCatching { URI(withScheme).port >= 0 }.getOrDefault(false)
    }

    fun normalize(input: String, useHttps: Boolean): ServerUrlResult {
        val value = normalizeWide(input.trim())
        if (value.isEmpty()) return ServerUrlResult.Invalid(ServerUrlResult.Reason.Empty)
        val explicitScheme = Regex("^[A-Za-z][A-Za-z0-9+.-]*://").find(value)?.value
        if (explicitScheme != null && explicitScheme.lowercase() !in setOf("http://", "https://")) {
            return ServerUrlResult.Invalid(ServerUrlResult.Reason.UnsupportedScheme)
        }
        val candidate = if (explicitScheme == null) "${if (useHttps) "https" else "http"}://$value" else value
        val parsed = candidate
            .toHttpUrlOrNull()
            ?: return ServerUrlResult.Invalid(ServerUrlResult.Reason.InvalidHost)
        if (parsed.username.isNotEmpty() || parsed.password.isNotEmpty()) {
            return ServerUrlResult.Invalid(ServerUrlResult.Reason.Credentials)
        }
        if (parsed.query != null || parsed.fragment != null) {
            return ServerUrlResult.Invalid(ServerUrlResult.Reason.QueryOrFragment)
        }
        val schemeHttps = parsed.scheme == "https"
        val hasExplicitPort = runCatching { URI(candidate).port >= 0 }.getOrDefault(false)
        val origin = parsed.newBuilder()
            .apply {
                if (!hasExplicitPort) {
                    port(
                        when {
                            // Explicit scheme follows the standard ports.
                            schemeHttps && explicitScheme != null -> HTTPS_PORT
                            // Bare host follows the NAS service convention 5666/5667.
                            explicitScheme == null && useHttps -> DEFAULT_HTTPS_PORT
                            explicitScheme != null -> HTTP_PORT
                            else -> DEFAULT_HTTP_PORT
                        },
                    )
                }
            }
            .encodedPath("/")
            .query(null)
            .fragment(null)
            .build()
        val path = parsed.encodedPath.trimEnd('/')
        val prefix = when {
            path.endsWith("/music/api/v1") -> path
            path.endsWith("/music") -> "$path/api/v1"
            path == "/" || path.isEmpty() -> "/music/api/v1"
            else -> "$path/music/api/v1"
        }
        val apiBase = origin.newBuilder().encodedPath("$prefix/").build()
        return ServerUrlResult.Valid(NormalizedServer(origin, apiBase, schemeHttps))
    }

    /**
     * Jellyfin URL normalization preserving reverse-proxy subpaths (e.g. `https://host/jellyfin`).
     * Bare hosts without an explicit port default to `8096`/`8920` (unless [defaultPort] overrides).
     */
    fun normalizeJellyfin(raw: String, useHttps: Boolean, defaultPort: Int? = null): ServerUrlResult {
        val value = normalizeWide(raw.trim())
        if (value.isEmpty()) return ServerUrlResult.Invalid(ServerUrlResult.Reason.Empty)
        val explicitScheme = Regex("^[A-Za-z][A-Za-z0-9+.-]*://").find(value)?.value
        if (explicitScheme != null && explicitScheme.lowercase() !in setOf("http://", "https://")) {
            return ServerUrlResult.Invalid(ServerUrlResult.Reason.UnsupportedScheme)
        }
        val candidate = if (explicitScheme == null) "${if (useHttps) "https" else "http"}://$value" else value
        val parsed = candidate.toHttpUrlOrNull()
            ?: return ServerUrlResult.Invalid(ServerUrlResult.Reason.InvalidHost)
        if (parsed.username.isNotEmpty() || parsed.password.isNotEmpty()) {
            return ServerUrlResult.Invalid(ServerUrlResult.Reason.Credentials)
        }
        if (parsed.query != null || parsed.fragment != null) {
            return ServerUrlResult.Invalid(ServerUrlResult.Reason.QueryOrFragment)
        }
        val schemeHttps = parsed.scheme == "https"
        val hasExplicitPort = runCatching { URI(candidate).port >= 0 }.getOrDefault(false)
        val portAdjusted = parsed.newBuilder()
            .apply {
                if (!hasExplicitPort) {
                    port(
                        when {
                            defaultPort != null -> defaultPort
                            schemeHttps && explicitScheme != null -> HTTPS_PORT
                            explicitScheme == null && useHttps -> JELLYFIN_HTTPS_PORT
                            explicitScheme != null -> HTTP_PORT
                            else -> JELLYFIN_HTTP_PORT
                        },
                    )
                }
            }
            .query(null)
            .fragment(null)
            .build()
        val path = portAdjusted.encodedPath.trimEnd('/')
        val baseUrl = if (path.isEmpty() || path == "/") {
            portAdjusted.newBuilder().encodedPath("/").build()
        } else {
            portAdjusted.newBuilder().encodedPath("$path/").build()
        }
        return ServerUrlResult.Valid(NormalizedServer(baseUrl, baseUrl, schemeHttps))
    }

    private const val DEFAULT_HTTP_PORT = 5666
    private const val DEFAULT_HTTPS_PORT = 5667
    private const val JELLYFIN_HTTP_PORT = 8096
    private const val JELLYFIN_HTTPS_PORT = 8920
    private const val HTTP_PORT = 80
    private const val HTTPS_PORT = 443
}

package com.fnmusic.tv.core.data.api

import java.net.InetAddress
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLSession

/**
 * Accepts hostname mismatches when the target host is a numeric IP literal
 * (NAS home-LAN or direct-IP access with a domain-issued certificate); every
 * domain host keeps strict verification through the platform verifier.
 * The certificate chain itself must still be system-trusted.
 */
class NasHostnameVerifier(
    private val fallback: HostnameVerifier,
) : HostnameVerifier {
    override fun verify(hostname: String, session: SSLSession): Boolean =
        isIpLiteralHost(hostname) || fallback.verify(hostname, session)

    companion object {
        private val IPV4_PATTERN = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")
        private val IPV6_CHARS_PATTERN = Regex("""^[0-9a-fA-F:]+(%[0-9a-zA-Z._-]+)?$""")

        fun isIpLiteralHost(host: String): Boolean {
            val bare = host.removeSurrounding("[", "]")
            if (IPV4_PATTERN.matches(bare)) {
                return bare.split('.').all { part -> part.toIntOrNull() in 0..255 }
            }
            if (bare.contains(':') && IPV6_CHARS_PATTERN.matches(bare)) {
                val withoutZone = bare.substringBefore('%')
                return runCatching { InetAddress.getByName(withoutZone) }.isSuccess
            }
            return false
        }
    }
}

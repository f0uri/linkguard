package com.f0uri.linkguard.engine.net

/** Abstraction over the network so the engine stays unit-testable. */
interface NetworkProbe {
    /** Follows redirects manually and reports the chain, or null when the host is unreachable. */
    suspend fun traceRedirects(url: String, maxHops: Int = 5): RedirectTrace

    /** Reads the TLS certificate presented by the host. */
    suspend fun inspectCertificate(host: String): CertificateInfo

    /** Fires a harmless HEAD/GET and returns aggregate facts about the answer. */
    suspend fun probeHost(url: String): HostProbe
}

data class RedirectHop(
    val url: String,
    val statusCode: Int,
    val location: String?,
) {
    val isRedirect: Boolean get() = statusCode in 300..399 && !location.isNullOrBlank()
}

data class RedirectTrace(
    val hops: List<RedirectHop> = emptyList(),
    val finalUrl: String? = null,
    val reached: Boolean = false,
    val errorMessage: String? = null,
) {
    val redirectCount: Int get() = hops.count { it.isRedirect }
    val httpsToHttp: Boolean
        get() {
            val secured = hops.filter { it.location != null }
            if (secured.isEmpty()) return false
            val firstHttp = hops.firstOrNull { it.url.startsWith("http://") }
            val downgrade = hops.any { hop ->
                val loc = hop.location ?: return@any false
                hop.url.startsWith("https://") && loc.startsWith("http://")
            }
            return downgrade || (firstHttp != null && hops.indexOf(firstHttp) > 0)
        }
}

data class CertificateInfo(
    val host: String,
    val valid: Boolean,
    val issuer: String? = null,
    val subject: String? = null,
    val notBefore: Long? = null,
    val notAfter: Long? = null,
    val daysRemaining: Int? = null,
    val protocol: String? = null,
    val selfSignedSuspect: Boolean = false,
    val errorMessage: String? = null,
) {
    val handshakeOk: Boolean get() = valid && errorMessage == null
}

data class HostProbe(
    val reachable: Boolean,
    val statusCode: Int? = null,
    val server: String? = null,
    val contentType: String? = null,
    val contentLength: Long? = null,
    val redirectsToLogin: Boolean = false,
    val hasCredentialForm: Boolean = false,
    val bodySnippet: String? = null,
    val errorMessage: String? = null,
    val latencyMs: Long = 0L,
)

/** Default probe that performs no network I/O (used by tests and previews). */
object OfflineProbe : NetworkProbe {
    override suspend fun traceRedirects(url: String, maxHops: Int): RedirectTrace =
        RedirectTrace(reached = false, errorMessage = "offline")

    override suspend fun inspectCertificate(host: String): CertificateInfo =
        CertificateInfo(host = host, valid = false, errorMessage = "offline")

    override suspend fun probeHost(url: String): HostProbe =
        HostProbe(reachable = false, errorMessage = "offline")
}

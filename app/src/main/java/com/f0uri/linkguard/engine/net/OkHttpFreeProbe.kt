package com.f0uri.linkguard.engine.net

import com.f0uri.linkguard.engine.ParsedUrl
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URL
import java.security.cert.X509Certificate
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import javax.net.ssl.TrustManagerFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Network probe built only on platform APIs (no OkHttp): the app has zero third-party
 * runtime dependencies, which keeps the APK small and the supply chain short.
 *
 * Two things make this probe honest:
 *  * the TLS socket reads the *real* certificate and lets the platform trust manager
 *    verify the chain, so self-signed or MITM certificates are reported as invalid;
 *  * redirects are followed manually, so the chain is observable instead of hidden.
 */
class PlatformNetworkProbe(
    private val connectTimeoutMs: Int = 6_000,
    private val readTimeoutMs: Int = 8_000,
) : NetworkProbe {

    override suspend fun traceRedirects(url: String, maxHops: Int): RedirectTrace = withContext(Dispatchers.IO) {
        val hops = mutableListOf<RedirectHop>()
        var current = url
        var reached = false
        var error: String? = null

        try {
            for (hop in 0 until maxHops) {
                val connection = openConnection(current)
                try {
                    connection.instanceFollowRedirects = false
                    connection.requestMethod = "GET"
                    connection.setRequestProperty("User-Agent", USER_AGENT)
                    connection.setRequestProperty("Accept", "*/*")
                    connection.setRequestProperty("Range", "bytes=0-2048")
                    val code = connection.responseCode
                    val location = connection.getHeaderField("Location")
                    hops += RedirectHop(current, code, location)
                    if (code in 300..399 && !location.isNullOrBlank()) {
                        current = resolve(current, location)
                        continue
                    }
                    reached = true
                    break
                } finally {
                    runCatching { connection.disconnect() }
                }
            }
        } catch (e: Exception) {
            error = e.message ?: e.javaClass.simpleName
        }

        RedirectTrace(
            hops = hops,
            finalUrl = hops.lastOrNull()?.url ?: url,
            reached = reached,
            errorMessage = error,
        )
    }

    override suspend fun inspectCertificate(host: String): CertificateInfo = withContext(Dispatchers.IO) {
        try {
            val context = SSLContext.getInstance("TLS")
            val tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
            tmf.init(null as java.security.KeyStore?)
            context.init(null, tmf.trustManagers, null)

            val socket = context.socketFactory.createSocket() as SSLSocket
            socket.connect(InetSocketAddress(host, 443), connectTimeoutMs)
            socket.soTimeout = readTimeoutMs
            val params = socket.sslParameters
            params.endpointIdentificationAlgorithm = "HTTPS"
            socket.sslParameters = params
            socket.startHandshake()
            val session = socket.session
            val peer = runCatching { session.peerCertificates.firstOrNull() as? X509Certificate }.getOrNull()
            val protocol = session.protocol
            socket.close()

            if (peer == null) {
                return@withContext CertificateInfo(host = host, valid = false, errorMessage = "لم تصل شهادة من الخادم")
            }
            val now = System.currentTimeMillis()
            val days = ((peer.notAfter.time - now) / 86_400_000L).toInt()
            val issuer = peer.issuerX500Principal.name
            val selfSigned = peer.subjectX500Principal.name == issuer
            CertificateInfo(
                host = host,
                valid = now in peer.notBefore.time..peer.notAfter.time,
                issuer = shortName(issuer),
                subject = shortName(peer.subjectX500Principal.name),
                notBefore = peer.notBefore.time,
                notAfter = peer.notAfter.time,
                daysRemaining = days,
                protocol = protocol,
                selfSignedSuspect = selfSigned,
            )
        } catch (e: Exception) {
            CertificateInfo(
                host = host,
                valid = false,
                errorMessage = e.message ?: e.javaClass.simpleName,
            )
        }
    }

    override suspend fun probeHost(url: String): HostProbe = withContext(Dispatchers.IO) {
        val started = System.currentTimeMillis()
        try {
            val connection = openConnection(url)
            try {
                connection.instanceFollowRedirects = true
                connection.requestMethod = "GET"
                connection.setRequestProperty("User-Agent", USER_AGENT)
                connection.setRequestProperty("Range", "bytes=0-8192")
                val code = connection.responseCode
                val target = connection.url.toString()
                val contentType = connection.contentType
                val snippet = if (contentType == null || contentType.contains("html", ignoreCase = true) || contentType.contains("text", ignoreCase = true)) {
                    runCatching {
                        val stream = if (code >= 400) connection.errorStream else connection.inputStream
                        stream?.use { inp ->
                            val buf = ByteArray(8192)
                            var total = 0
                            while (total < buf.size) {
                                val r = inp.read(buf, total, buf.size - total)
                                if (r <= 0) break
                                total += r
                            }
                            String(buf, 0, total, Charsets.UTF_8)
                        }
                    }.getOrNull()
                } else {
                    null
                }
                val lowerSnippet = snippet?.lowercase().orEmpty()
                val hasCredForm = lowerSnippet.contains("type=\"password\"") ||
                    lowerSnippet.contains("type='password'") ||
                    lowerSnippet.contains("type=password") ||
                    (snippet?.contains("كلمة المرور") == true && snippet.contains("البريد الإلكتروني")) ||
                    lowerSnippet.contains("does not point to an offer")

                HostProbe(
                    reachable = true,
                    statusCode = code,
                    server = connection.getHeaderField("Server"),
                    contentType = contentType,
                    contentLength = connection.getHeaderFieldLong("Content-Length", -1L).takeIf { it >= 0 },
                    redirectsToLogin = code in 300..399 && target.contains("login", ignoreCase = true),
                    hasCredentialForm = hasCredForm,
                    bodySnippet = snippet?.take(512),
                    latencyMs = System.currentTimeMillis() - started,
                )
            } finally {
                runCatching { connection.disconnect() }
            }
        } catch (e: Exception) {
            HostProbe(
                reachable = false,
                errorMessage = e.message ?: e.javaClass.simpleName,
                latencyMs = System.currentTimeMillis() - started,
            )
        }
    }

    private fun openConnection(url: String): HttpURLConnection {
        val raw = ParsedUrl.parse(url).normalized
        val opened = URL(raw).openConnection()
        if (opened is HttpsURLConnection) {
            opened.connectTimeout = connectTimeoutMs
            opened.readTimeout = readTimeoutMs
        } else if (opened is HttpURLConnection) {
            opened.connectTimeout = connectTimeoutMs
            opened.readTimeout = readTimeoutMs
        }
        return opened as HttpURLConnection
    }

    private fun resolve(base: String, location: String): String {
        return try {
            val baseUrl = URL(base)
            URL(baseUrl, location).toString()
        } catch (_: Exception) {
            location
        }
    }

    private fun shortName(dn: String): String {
        val cn = Regex("CN=([^,]+)").find(dn)?.groupValues?.get(1)
        if (cn != null) return cn.trim()
        val o = Regex("O=([^,]+)").find(dn)?.groupValues?.get(1)
        return (o ?: dn).trim().take(60)
    }

    private companion object {
        const val USER_AGENT = "Mozilla/5.0 (Linux; Android 14) LinkGuard/1.0 (safe link preview)"
    }
}

/** Small helper so previews and unit tests can use a fake without touching sockets. */
fun interface SocketFactoryShim {
    fun connect(host: String, port: Int): Socket
}

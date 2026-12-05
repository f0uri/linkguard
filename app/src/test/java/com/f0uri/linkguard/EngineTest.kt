package com.f0uri.linkguard

import com.f0uri.linkguard.engine.DomainAnalyzer
import com.f0uri.linkguard.engine.ParsedUrl
import com.f0uri.linkguard.engine.PhishingDetector
import com.f0uri.linkguard.engine.ReputationAnalyzer
import com.f0uri.linkguard.engine.ScanEngine
import com.f0uri.linkguard.engine.ScanOptions
import com.f0uri.linkguard.engine.TextNorm
import com.f0uri.linkguard.engine.UrlAnalyzer
import com.f0uri.linkguard.engine.model.LayerId
import com.f0uri.linkguard.engine.model.RiskLevel
import com.f0uri.linkguard.engine.model.ScanEvent
import com.f0uri.linkguard.engine.model.ScanReport
import com.f0uri.linkguard.engine.net.CertificateInfo
import com.f0uri.linkguard.engine.net.HostProbe
import com.f0uri.linkguard.engine.net.NetworkProbe
import com.f0uri.linkguard.engine.net.OfflineProbe
import com.f0uri.linkguard.engine.net.OnlineReputationClient
import com.f0uri.linkguard.engine.net.RedirectHop
import com.f0uri.linkguard.engine.net.RedirectTrace
import com.f0uri.linkguard.engine.net.ReputationHttpResponse
import com.f0uri.linkguard.engine.net.ReputationHttpTransport
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Fake probe so the engine can be exercised without a network. */
private class FakeProbe(
    private val trace: RedirectTrace = RedirectTrace(
        hops = listOf(RedirectHop("https://example.com", 200, null)),
        finalUrl = "https://example.com",
        reached = true,
    ),
    private val certificate: CertificateInfo = CertificateInfo(
        host = "example.com",
        valid = true,
        issuer = "R11",
        daysRemaining = 60,
        protocol = "TLSv1.3",
    ),
    private val probe: HostProbe = HostProbe(reachable = true, statusCode = 200, server = "nginx"),
) : NetworkProbe {
    override suspend fun traceRedirects(url: String, maxHops: Int) = trace
    override suspend fun inspectCertificate(host: String) = certificate
    override suspend fun probeHost(url: String) = probe
}

private fun ScanEngine.scanBlocking(url: String, options: ScanOptions = ScanOptions()): ScanReport = runBlocking {
    val events: List<ScanEvent> = scan(url, options).toList()
    val completed = events.filterIsInstance<ScanEvent.Completed>().firstOrNull()
    assertNotNull("scan did not complete for $url", completed)
    completed!!.report
}

class ParsedUrlTest {

    @Test
    fun `bare domain gets https prefix`() {
        val parsed = ParsedUrl.parse("example.com/login")
        assertEquals("https", parsed.scheme)
        assertEquals("example.com", parsed.host)
        assertEquals("/login", parsed.path)
    }

    @Test
    fun `userinfo is separated from host`() {
        val parsed = ParsedUrl.parse("https://paypal.com@evil.example.co.uk/a")
        assertEquals("paypal.com", parsed.userInfo)
        assertEquals("evil.example.co.uk", parsed.host)
    }

    @Test
    fun `port and query are parsed`() {
        val parsed = ParsedUrl.parse("http://a.example.com:8080/x?y=1&z=2")
        assertEquals(8080, parsed.port)
        assertEquals(mapOf("y" to "1", "z" to "2"), parsed.queryParams)
        assertEquals("example.com", DomainAnalyzer.registrableDomain(parsed.host))
    }

    @Test
    fun `two level suffix keeps three labels`() {
        assertEquals("bank.co.uk", DomainAnalyzer.registrableDomain("login.secure.bank.co.uk"))
        assertEquals("attijariwafabank.com", DomainAnalyzer.registrableDomain("www.attijariwafabank.com"))
    }

    @Test
    fun `looksLikeUrl rejects prose`() {
        assertFalse(ParsedUrl.looksLikeUrl("مرحبا كيف حالك"))
        assertFalse(ParsedUrl.looksLikeUrl("hello world"))
        assertTrue(ParsedUrl.looksLikeUrl("https://example.com"))
        assertTrue(ParsedUrl.looksLikeUrl("example.com"))
    }
}

class LayerTest {

    @Test
    fun `javascript protocol is fatal`() {
        val parsed = ParsedUrl.parse("javascript:alert(1)")
        val result = UrlAnalyzer.analyze(parsed)
        assertTrue(result.fatal)
        assertTrue(result.findings.any { it.title.contains("بروتوكول خطير") })
    }

    @Test
    fun `brand inside foreign domain is critical`() {
        val matches = DomainAnalyzer.brandMatches("login-paypal-secure.top")
        assertTrue(matches.any { it.brand == "paypal" })
        assertTrue(matches.none { it.kind == DomainAnalyzer.MatchKind.EXACT_TRUSTED })
    }

    @Test
    fun `official domain is trusted`() {
        val matches = DomainAnalyzer.brandMatches("www.paypal.com")
        assertTrue(matches.any { it.kind == DomainAnalyzer.MatchKind.EXACT_TRUSTED })
    }

    @Test
    fun `typo domain is detected`() {
        assertTrue(DomainAnalyzer.isTypoOf("gooogle", "google"))
        assertTrue(DomainAnalyzer.isTypoOf("goole", "google"))
        assertFalse(DomainAnalyzer.isTypoOf("google", "google"))
    }

    @Test
    fun `mixed scripts are flagged`() {
        assertTrue(DomainAnalyzer.mixedScripts("pаypal")) // Cyrillic 'а'
        assertFalse(DomainAnalyzer.mixedScripts("paypal"))
    }

    @Test
    fun `arabic lure keywords are understood`() {
        val result = PhishingDetector.analyze(
            ParsedUrl.parse("https://bank-verify.top/%D8%AA%D8%AD%D8%AF%D9%8A%D8%AB/%D8%AD%D8%B3%D8%A7%D8%A8"),
        )
        assertTrue(result.risk > 0)
    }

    @Test
    fun `executable download is critical`() {
        val result = UrlAnalyzer.analyze(ParsedUrl.parse("https://cdn.example.com/setup/invoice.apk"))
        assertTrue(result.findings.any { it.title.contains("ملف تنفيذي") })
    }
}

class ScoringTest {

    @Test
    fun `clean https page is safe`() {
        val report = ScanEngine(FakeProbe()).scanBlocking("https://example.com")
        assertEquals(RiskLevel.SAFE, report.riskLevel)
        assertTrue(report.confidence > 50)
    }

    @Test
    fun `phishing domain is dangerous`() {
        val report = ScanEngine(FakeProbe()).scanBlocking("https://secure-paypal-login.tk/verify")
        assertTrue(report.riskLevel.isDangerous)
        assertTrue(report.reasons.isNotEmpty())
        assertTrue(report.recommendation.contains("لا"))
    }

    @Test
    fun `offline scan reports lower confidence`() {
        val online = ScanEngine(FakeProbe()).scanBlocking("https://example.com")
        val offline = ScanEngine(FakeProbe()).scanBlocking(
            "https://example.com",
            ScanOptions(allowNetwork = false),
        )
        assertTrue(offline.confidence < online.confidence)
        assertTrue(offline.layers.any { it.layer == LayerId.SSL_CHECK })
    }

    @Test
    fun `invalid certificate raises risk`() {
        val badCert = FakeProbe(
            certificate = CertificateInfo(
                host = "example.com",
                valid = false,
                errorMessage = "certificate has expired",
            ),
        )
        val report = ScanEngine(badCert).scanBlocking("https://example.com")
        assertTrue(report.layers.first { it.layer == LayerId.SSL_CHECK }.status != com.f0uri.linkguard.engine.model.LayerStatus.PASSED)
    }

    @Test
    fun `redirect to foreign brand domain escalates`() {
        val probe = FakeProbe(
            trace = RedirectTrace(
                hops = listOf(
                    RedirectHop("https://bit.ly/abc", 301, "https://paypa1.com/login"),
                    RedirectHop("https://paypa1.com/login", 200, null),
                ),
                finalUrl = "https://paypa1.com/login",
                reached = true,
            ),
        )
        val report = ScanEngine(probe).scanBlocking("https://bit.ly/abc")
        val redirect = report.layers.first { it.layer == LayerId.REDIRECT_CHECK }
        assertTrue(redirect.risk > 0)
    }

    @Test
    fun `all six layers run on a normal scan`() {
        val report = ScanEngine(FakeProbe()).scanBlocking("https://www.google.com/search?q=linkguard")
        assertEquals(6, report.layers.size)
        assertEquals(LayerId.entries.toList(), report.layers.map { it.layer })
    }
}

class ReputationAndScamCampaignTest {

    @Test
    fun `khtiomlimited scam link is rated dangerous both online and offline`() {
        val scamUrl = "http://khtiomlimited.net/YXIvU3hic0dlay80dDhKN2w4azB6NGg3bA"
        assertEquals("ar/SxbsGek/4t8J7l8k0z4h7l", TextNorm.decodeBase64Route("YXIvU3hic0dlay80dDhKN2w4azB6NGg3bA"))

        val offlineReport = ScanEngine(OfflineProbe).scanBlocking(
            scamUrl,
            ScanOptions(allowNetwork = false, allowOnlineReputation = false, allowExternalReputation = false),
        )
        assertTrue("Expected offline verdict to be dangerous, got ${offlineReport.riskLevel} (${offlineReport.riskScore})", offlineReport.riskLevel.isDangerous)
        assertTrue(offlineReport.riskScore >= 78)

        val httpsReport = ScanEngine(FakeProbe()).scanBlocking("https://khtiomlimited.net/YXIvU3hic0dlay80dDhKN2w4azB6NGg3bA")
        assertTrue("Expected https verdict to be dangerous, got ${httpsReport.riskLevel}", httpsReport.riskLevel.isDangerous)
    }

    @Test
    fun `online reputation feed flags listed domain without sending full url`() = runBlocking {
        val requestedGetUrls = mutableListOf<String>()
        val requestedPostUrls = mutableListOf<String>()
        val fakeTransport = object : ReputationHttpTransport {
            override fun get(url: String, headers: Map<String, String>): ReputationHttpResponse {
                requestedGetUrls += url
                val body = "||malicious-job-offer.net^\n||evil-phish-portal.org^\n".toByteArray(Charsets.UTF_8)
                return ReputationHttpResponse(200, body)
            }

            override fun post(url: String, headers: Map<String, String>, body: ByteArray): ReputationHttpResponse {
                requestedPostUrls += url
                return ReputationHttpResponse(200, """{"query_status":"no_results"}""".toByteArray())
            }
        }

        val client = OnlineReputationClient(httpTransport = fakeTransport)
        val secretTarget = "https://malicious-job-offer.net/private/token-abc-123"
        val report = ScanEngine(FakeProbe(), reputationSource = client).scanBlocking(
            secretTarget,
            ScanOptions(allowNetwork = true, allowOnlineReputation = true, allowExternalReputation = false),
        )

        assertTrue(report.riskLevel.isDangerous)
        assertTrue("Full URL must NEVER be sent without explicit consent", requestedPostUrls.isEmpty())
        assertTrue(requestedGetUrls.none { it.contains("malicious-job-offer.net") || it.contains("token-abc-123") })
    }

    @Test
    fun `safe browsing hash prefix sends only 4 byte prefix and never full url`() = runBlocking {
        val target = "https://unlisted-phish-example.com/login"
        val parsed = ParsedUrl.parse(target)
        val exprHash = OnlineReputationClient.sha256("unlisted-phish-example.com/login")

        val encodedHash = java.util.Base64.getEncoder().encodeToString(exprHash)
        val response = """{"fullHashes":[{"fullHash":"$encodedHash"}]}""".toByteArray()

        val seenRequests = mutableListOf<String>()
        val fakeTransport = object : ReputationHttpTransport {
            override fun get(url: String, headers: Map<String, String>): ReputationHttpResponse {
                seenRequests += url
                return if (url.contains("safebrowsing.googleapis.com")) {
                    ReputationHttpResponse(200, response)
                } else {
                    ReputationHttpResponse(200, ByteArray(0))
                }
            }

            override fun post(url: String, headers: Map<String, String>, body: ByteArray): ReputationHttpResponse =
                ReputationHttpResponse(404, ByteArray(0))
        }

        val client = OnlineReputationClient(
            safeBrowsingApiKeyProvider = { "USER_TEST_KEY" },
            httpTransport = fakeTransport,
        )
        val verdict = client.lookup(target, allowFullUrl = false)
        assertNotNull(verdict)
        assertTrue(verdict!!.knownBad)
        val gsbCall = seenRequests.first { it.contains("safebrowsing.googleapis.com") }
        assertFalse("Full host/URL must never appear in Safe Browsing hash-prefix request", gsbCall.contains("unlisted-phish-example"))
        assertTrue(gsbCall.contains("hashPrefixes="))
    }

    @Test
    fun `local engine continues cleanly when online reputation fails or is disabled`() {
        val failingTransport = object : ReputationHttpTransport {
            override fun get(url: String, headers: Map<String, String>): ReputationHttpResponse =
                throw RuntimeException("network unreachable")

            override fun post(url: String, headers: Map<String, String>, body: ByteArray): ReputationHttpResponse =
                throw RuntimeException("network unreachable")
        }
        val client = OnlineReputationClient(httpTransport = failingTransport)
        val report = ScanEngine(OfflineProbe, reputationSource = client).scanBlocking(
            "https://secure-paypal-login.tk/verify",
            ScanOptions(allowNetwork = false, allowOnlineReputation = true, allowExternalReputation = false),
        )
        assertTrue(report.riskLevel.isDangerous)
    }
}

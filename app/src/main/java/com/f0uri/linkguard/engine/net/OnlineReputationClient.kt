package com.f0uri.linkguard.engine.net

import com.f0uri.linkguard.engine.DomainAnalyzer
import com.f0uri.linkguard.engine.ParsedUrl
import com.f0uri.linkguard.engine.ReputationAnalyzer
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Privacy-first online reputation provider for Layer 6 (Reputation Check):
 *
 * 1. **Keyless Feed Mode (Zero URL Disclosure — Default when Online Reputation is ON)**:
 *    Downloads public Adblock-format domain feeds derived from Abuse.ch URLhaus and
 *    OpenPhish / PhishTank, caches them locally on disk with ETag/TTL, and matches
 *    candidate hosts via SHA-256 / domain set entirely on-device. The scanned URL is
 *    NEVER transmitted to any server in this mode.
 *
 * 2. **Google Safe Browsing v5 Hash-Prefix Mode (4-Byte SHA-256 Prefix — Zero Full-URL Disclosure)**:
 *    When the user enters their own Google Safe Browsing API key in Settings (no key is
 *    ever embedded in the source code), queries `v5/hashes:search` with ONLY 4-byte
 *    SHA-256 hash prefixes of canonicalized suffix/prefix URL expressions, then compares
 *    any returned 32-byte full hashes locally.
 *
 * 3. **Full-URL External Lookup Mode (Strict Explicit Consent Only)**:
 *    Only when `allowFullUrlLookup == true` (gated behind an explicit consent dialog in
 *    Settings) may the full URL be sent to URLhaus `v1/url/` for exact path lookup.
 */
class OnlineReputationClient(
    private val cacheDir: File? = null,
    private val safeBrowsingApiKeyProvider: () -> String = { "" },
    private val urlhausAuthKeyProvider: () -> String = { "" },
    private val httpTransport: ReputationHttpTransport = PlatformReputationHttpTransport(),
    private val clock: () -> Long = System::currentTimeMillis,
    private val feedTtlMs: Long = 6L * 60L * 60L * 1000L, // 6 hours
) : ReputationAnalyzer.ReputationSource {

    override val name: String = "URLhaus · PhishFeed · Safe Browsing"

    private val feedMutex = Mutex()
    @Volatile private var memoryDomains: Set<String> = emptySet()
    @Volatile private var memoryLoadedAt: Long = 0L

    override suspend fun lookup(
        url: String,
        allowFullUrl: Boolean,
    ): ReputationAnalyzer.ReputationVerdict? = withContext(Dispatchers.IO) {
        val parsed = ParsedUrl.parse(url)
        val host = parsed.hostLower
        if (host.isBlank()) return@withContext null
        val regDomain = DomainAnalyzer.registrableDomain(host)

        val matchedSources = mutableListOf<String>()
        var checkedAnyOnlineSource = false

        // 1. Keyless URLhaus + PhishTank/OpenPhish domain feeds (privacy-preserving: 0 bytes of target URL sent)
        val feedDomains = runCatching { loadThreatDomains() }.getOrNull()
        if (!feedDomains.isNullOrEmpty()) {
            checkedAnyOnlineSource = true
            if (host in feedDomains || (regDomain.isNotEmpty() && regDomain in feedDomains)) {
                matchedSources += "قوائم URLhaus / OpenPhish المحدّثة"
            }
        }

        // 2. Optional Google Safe Browsing v5 4-byte SHA-256 hash-prefix lookup (user-supplied key only; never sends full URL)
        val gsbKey = safeBrowsingApiKeyProvider().trim()
        if (gsbKey.isNotEmpty()) {
            val gsbHit = runCatching { querySafeBrowsingHashPrefix(parsed, gsbKey) }.getOrNull()
            if (gsbHit != null) {
                checkedAnyOnlineSource = true
                if (gsbHit) {
                    matchedSources += "Google Safe Browsing (تطابق بصمة تجزئة)"
                }
            }
        }

        // 3. Optional Full-URL URLhaus API check — STRICTLY ONLY when user gave explicit consent in Settings
        if (allowFullUrl) {
            val urlhausHit = runCatching {
                queryUrlhausFullUrl(parsed.normalized, urlhausAuthKeyProvider().trim())
            }.getOrNull()
            if (urlhausHit != null) {
                checkedAnyOnlineSource = true
                if (urlhausHit) {
                    matchedSources += "قاعدة بيانات URLhaus المباشرة"
                }
            }
        }

        if (!checkedAnyOnlineSource) return@withContext null

        if (matchedSources.isNotEmpty()) {
            ReputationAnalyzer.ReputationVerdict(
                knownBad = true,
                score = 75,
                note = "النطاق «${regDomain.ifBlank { host }}» مُدرج كتهديد نشط في: ${matchedSources.joinToString(" + ")}.",
                privacyPreserved = !allowFullUrl,
            )
        } else {
            val modeNote = when {
                allowFullUrl -> "تم التحقق عبر قواعد السمعة المباشرة بموافقتك الصريحة ولم يُرصد بلاغ مسجّل بعد."
                gsbKey.isNotEmpty() -> "تم فحص السمعة عبر الإنترنت بطريقة حفظ الخصوصية (قوائم التهديدات + بصمة تجزئة 4 بايت دون إرسال الرابط)."
                else -> "تم فحص السمعة عبر الإنترنت عبر قوائم URLhaus والتصيّد المحدّثة دون إرسال رابطك لأي خادم."
            }
            ReputationAnalyzer.ReputationVerdict(
                knownBad = false,
                score = 0,
                note = modeNote,
                privacyPreserved = !allowFullUrl,
            )
        }
    }

    private suspend fun loadThreatDomains(): Set<String> = feedMutex.withLock {
        val now = clock()
        if (memoryDomains.isNotEmpty() && now - memoryLoadedAt < feedTtlMs) {
            return@withLock memoryDomains
        }

        val cacheFile = cacheDir?.let { File(it, "reputation_domains_v1.txt") }
        if (cacheFile != null && cacheFile.exists() && now - cacheFile.lastModified() < feedTtlMs) {
            val cached = runCatching {
                cacheFile.readLines(Charsets.UTF_8)
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .toSet()
            }.getOrDefault(emptySet())
            if (cached.isNotEmpty()) {
                memoryDomains = cached
                memoryLoadedAt = now
                return@withLock cached
            }
        }

        val merged = HashSet<String>(24_000)
        for (feedUrl in KEYLESS_FEEDS) {
            val res = runCatching { httpTransport.get(feedUrl, emptyMap()) }.getOrNull() ?: continue
            if (res.statusCode in 200..299 && res.body.isNotEmpty()) {
                val text = String(res.body, Charsets.UTF_8)
                parseAdblockAndHostLines(text, merged)
            }
        }

        if (merged.isNotEmpty()) {
            memoryDomains = merged
            memoryLoadedAt = now
            if (cacheFile != null) {
                runCatching {
                    cacheFile.parentFile?.mkdirs()
                    cacheFile.writeText(merged.joinToString("\n"), Charsets.UTF_8)
                }
            }
            return@withLock merged
        }

        // Offline fallback to stale disk cache if network failed
        if (cacheFile != null && cacheFile.exists()) {
            val stale = runCatching {
                cacheFile.readLines(Charsets.UTF_8).map { it.trim() }.filter { it.isNotEmpty() }.toSet()
            }.getOrDefault(emptySet())
            if (stale.isNotEmpty()) {
                memoryDomains = stale
                memoryLoadedAt = now
                return@withLock stale
            }
        }

        emptySet()
    }

    /**
     * Google Safe Browsing v5 privacy-preserving lookup:
     * Sends ONLY 4-byte SHA-256 prefixes (`hashPrefixes=...`) — never the URL or host!
     * Compares full 32-byte SHA-256 digests returned in the JSON payload locally.
     */
    internal fun querySafeBrowsingHashPrefix(parsed: ParsedUrl, apiKey: String): Boolean? {
        val expressions = canonicalExpressions(parsed)
        if (expressions.isEmpty()) return null
        val fullHashes: Map<String, ByteArray> = expressions.associateWith { sha256(it) }
        val prefixesB64 = fullHashes.values
            .map { Base64.getUrlEncoder().withoutPadding().encodeToString(it.copyOfRange(0, 4)) }
            .distinct()
            .take(30)

        val query = buildString {
            append("key=").append(URLEncoder.encode(apiKey, "UTF-8"))
            for (p in prefixesB64) {
                append("&hashPrefixes=").append(URLEncoder.encode(p, "UTF-8"))
            }
        }
        val endpoint = "https://safebrowsing.googleapis.com/v5/hashes:search?$query"
        val res = httpTransport.get(endpoint, emptyMap())
        if (res.statusCode !in 200..299) return null
        // The REST endpoint returns JSON, not protobuf. Malformed or unexpected
        // responses are unavailable, never evidence that a URL is clean.
        val returnedHashes = try {
            val json = JSONObject(String(res.body, Charsets.UTF_8))
            val entries = json.optJSONArray("fullHashes")
            if (entries == null) {
                if (json.has("fullHashes")) return null
                emptyList()
            } else {
                (0 until entries.length()).map { i ->
                    val encoded = entries.getJSONObject(i).getString("fullHash")
                    Base64.getDecoder().decode(encoded).also { require(it.size == 32) }
                }
            }
        } catch (_: Exception) {
            return null
        }
        return fullHashes.values.any { local ->
            returnedHashes.any { remote -> remote.contentEquals(local) }
        }
    }

    /**
     * Explicit-consent-only URLhaus v1 lookup. Never invoked when `allowFullUrl == false`.
     */
    private fun queryUrlhausFullUrl(normalizedUrl: String, authKey: String): Boolean? {
        val form = "url=" + URLEncoder.encode(normalizedUrl, "UTF-8")
        val headers = buildMap {
            put("Content-Type", "application/x-www-form-urlencoded")
            if (authKey.isNotEmpty()) put("Auth-Key", authKey)
        }
        val res = httpTransport.post(
            url = "https://urlhaus-api.abuse.ch/v1/url/",
            headers = headers,
            body = form.toByteArray(Charsets.UTF_8),
        )
        if (res.statusCode !in 200..299) return null
        val json = String(res.body, Charsets.UTF_8)
        return when {
            json.contains("\"query_status\":\"ok\"") || json.contains("\"query_status\": \"ok\"") -> true
            json.contains("\"query_status\":\"no_results\"") || json.contains("\"query_status\": \"no_results\"") -> false
            else -> null
        }
    }

    companion object {
        val KEYLESS_FEEDS: List<String> = listOf(
            // Compiled twice daily from Abuse.ch URLhaus online malware database (keyless, CC0/MIT)
            "https://raw.githubusercontent.com/AdguardTeam/HostlistsRegistry/main/filters/security/filter_11_MaliciousURLBlocklist/filter.txt",
            // Compiled twice daily from OpenPhish & PhishTank active phishing URLs (keyless)
            "https://raw.githubusercontent.com/AdguardTeam/HostlistsRegistry/main/filters/security/filter_30_PhishingURLBlocklist/filter.txt",
        )

        internal fun parseAdblockAndHostLines(text: String, sink: MutableSet<String>) {
            for (rawLine in text.lineSequence()) {
                val line = rawLine.trim()
                if (line.isEmpty() || line.startsWith("!") || line.startsWith("#") || line.startsWith("@@")) continue
                val candidate = when {
                    line.startsWith("||") -> {
                        if (line.substringBefore('$').contains('/')) continue
                        line.removePrefix("||")
                            .substringBefore('^')
                            .substringBefore('/')
                            .substringBefore('$')
                    }
                    line.startsWith("0.0.0.0 ") || line.startsWith("127.0.0.1 ") -> {
                        line.substringAfter(' ').trim().substringBefore('#').trim()
                    }
                    else -> line.substringBefore('/').substringBefore('^').substringBefore('$')
                }.lowercase().trimEnd('.')

                if (candidate.length in 4..253 && candidate.contains('.') && !candidate.contains(' ') && !candidate.contains('*')) {
                    sink += candidate
                }
            }
        }

        /** Produces Safe Browsing suffix/prefix expressions (host/path combinations) for SHA-256 hashing. */
        internal fun canonicalExpressions(parsed: ParsedUrl): List<String> {
            val host = parsed.hostLower.trimEnd('.')
            if (host.isEmpty()) return emptyList()
            val labels = host.split('.').filter { it.isNotEmpty() }
            val hostSuffixes = buildList {
                add(host)
                for (i in 1 until labels.size - 1) {
                    val suffix = labels.subList(i, labels.size).joinToString(".")
                    if (suffix.contains('.')) add(suffix)
                }
            }.distinct().take(5)

            val cleanPath = parsed.path.ifEmpty { "/" }.let { if (it.startsWith("/")) it else "/$it" }
            val pathPrefixes = buildList {
                if (parsed.query.isNotEmpty()) add("$cleanPath?${parsed.query}")
                add(cleanPath)
                add("/")
                val segs = cleanPath.split('/').filter { it.isNotEmpty() }.take(3)
                var acc = ""
                for (s in segs) {
                    acc += "/$s/"
                    add(acc)
                }
            }.distinct().take(6)

            val out = ArrayList<String>(hostSuffixes.size * pathPrefixes.size)
            for (h in hostSuffixes) {
                for (p in pathPrefixes) {
                    out += "$h$p"
                }
            }
            return out.distinct()
        }

        internal fun sha256(text: String): ByteArray =
            MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))


    }
}

data class ReputationHttpResponse(
    val statusCode: Int,
    val body: ByteArray,
)

interface ReputationHttpTransport {
    fun get(url: String, headers: Map<String, String>): ReputationHttpResponse
    fun post(url: String, headers: Map<String, String>, body: ByteArray): ReputationHttpResponse
}

class PlatformReputationHttpTransport(
    private val connectTimeoutMs: Int = 6_000,
    private val readTimeoutMs: Int = 8_000,
    private val maxBytes: Int = 2 * 1024 * 1024,
) : ReputationHttpTransport {

    override fun get(url: String, headers: Map<String, String>): ReputationHttpResponse {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = false
            requestMethod = "GET"
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            setRequestProperty("User-Agent", "LinkGuard/1.0.1")
            headers.forEach { (k, v) -> setRequestProperty(k, v) }
        }
        return try {
            val code = conn.responseCode
            val stream = if (code >= 400) conn.errorStream else conn.inputStream
            val bytes = stream?.use { readCapped(it, maxBytes) } ?: ByteArray(0)
            ReputationHttpResponse(code, bytes)
        } finally {
            runCatching { conn.disconnect() }
        }
    }

    override fun post(url: String, headers: Map<String, String>, body: ByteArray): ReputationHttpResponse {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = false
            requestMethod = "POST"
            doOutput = true
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            setRequestProperty("User-Agent", "LinkGuard/1.0.1")
            headers.forEach { (k, v) -> setRequestProperty(k, v) }
        }
        return try {
            conn.outputStream.use { it.write(body) }
            val code = conn.responseCode
            val stream = if (code >= 400) conn.errorStream else conn.inputStream
            val bytes = stream?.use { readCapped(it, maxBytes) } ?: ByteArray(0)
            ReputationHttpResponse(code, bytes)
        } finally {
            runCatching { conn.disconnect() }
        }
    }

    private fun readCapped(input: java.io.InputStream, limit: Int): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var total = 0
        while (total < limit) {
            val r = input.read(buf, 0, minOf(buf.size, limit - total))
            if (r <= 0) break
            out.write(buf, 0, r)
            total += r
        }
        if (total == limit && input.read() != -1) {
            throw java.io.IOException("Reputation response exceeds size limit")
        }
        return out.toByteArray()
    }
}

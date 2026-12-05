package com.f0uri.linkguard.engine

import com.f0uri.linkguard.engine.model.DomainInfo
import com.f0uri.linkguard.engine.model.Finding
import com.f0uri.linkguard.engine.model.LayerId
import com.f0uri.linkguard.engine.model.LayerResult
import com.f0uri.linkguard.engine.model.LayerStatus
import com.f0uri.linkguard.engine.model.RiskLevel
import com.f0uri.linkguard.engine.model.ScanEvent
import com.f0uri.linkguard.engine.model.ScanReport
import com.f0uri.linkguard.engine.model.Severity
import com.f0uri.linkguard.engine.net.CertificateInfo
import com.f0uri.linkguard.engine.net.HostProbe
import com.f0uri.linkguard.engine.net.NetworkProbe
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** Options that control how far a scan is allowed to reach. */
data class ScanOptions(
    /** Network layers (redirects, TLS, host probe). Off = strict on-device mode. */
    val allowNetwork: Boolean = true,
    /** Privacy-preserving online reputation check (keyless feeds + 4-byte hash prefix; never sends full URL). */
    val allowOnlineReputation: Boolean = true,
    /** Explicit user consent before sending the full URL to an external reputation service. */
    val allowExternalReputation: Boolean = false,
    val maxRedirectHops: Int = 5,
)

/**
 * LinkGuard's six-layer engine. Layers 1–3 are instantaneous and always on-device.
 * Layers 4–6 only touch the network inside the app's own sandbox and never share the
 * URL with a third party unless [ScanOptions.allowExternalReputation] is true.
 */
class ScanEngine(
    private val probe: NetworkProbe,
    private val clock: () -> Long = System::currentTimeMillis,
    private val idFactory: () -> String = { UUID.randomUUID().toString() },
    private val reputationSource: ReputationAnalyzer.ReputationSource? = null,
) {

    fun scan(rawUrl: String, options: ScanOptions = ScanOptions()): Flow<ScanEvent> = flow {
        val startedAt = clock()
        val parsed = ParsedUrl.parse(rawUrl)

        // ---- Layer 1: URL Analysis -------------------------------------------------
        var tick = clock()
        emit(ScanEvent.LayerStarted(LayerId.URL_ANALYSIS))
        val urlResult = UrlAnalyzer.analyze(parsed)
        val urlLayer = LayerResult(
            layer = LayerId.URL_ANALYSIS,
            status = statusOf(urlResult.risk, urlResult.fatal),
            summary = summarize(urlResult.findings, urlResult.risk),
            findings = urlResult.findings,
            risk = urlResult.risk,
            durationMs = clock() - tick,
        )
        emit(ScanEvent.LayerFinished(urlLayer))

        if (urlResult.fatal) {
            emit(
                ScanEvent.Completed(
                    assemble(
                        parsed = parsed,
                        layers = listOf(urlLayer),
                        options = options,
                        startedAt = startedAt,
                        domainInfo = DomainAnalyzer.buildDomainInfo(parsed),
                        finalUrl = null,
                    ),
                ),
            )
            return@flow
        }

        // ---- Layer 2: Domain Check -------------------------------------------------
        tick = clock()
        emit(ScanEvent.LayerStarted(LayerId.DOMAIN_CHECK))
        val (domainFindings, domainRisk) = DomainAnalyzer.analyze(parsed)
        val domainLayer = LayerResult(
            layer = LayerId.DOMAIN_CHECK,
            status = statusOf(domainRisk, false),
            summary = summarize(domainFindings, domainRisk),
            findings = domainFindings,
            risk = domainRisk,
            durationMs = clock() - tick,
        )
        emit(ScanEvent.LayerFinished(domainLayer))

        // ---- Layer 3: Phishing Detection -------------------------------------------
        tick = clock()
        emit(ScanEvent.LayerStarted(LayerId.PHISHING_DETECTION))
        val phishing = PhishingDetector.analyze(parsed)
        val phishingLayer = LayerResult(
            layer = LayerId.PHISHING_DETECTION,
            status = statusOf(phishing.risk, false),
            summary = summarize(phishing.findings, phishing.risk),
            findings = phishing.findings,
            risk = phishing.risk,
            durationMs = clock() - tick,
        )
        emit(ScanEvent.LayerFinished(phishingLayer))

        // ---- Layers 4–6: network-assisted -------------------------------------------
        var certificate: CertificateInfo? = null
        var hostProbe: HostProbe? = null

        tick = clock()
        emit(ScanEvent.LayerStarted(LayerId.REDIRECT_CHECK))
        val redirectTrace = if (options.allowNetwork && parsed.isWebScheme && parsed.host.isNotBlank()) {
            runCatching { probe.traceRedirects(parsed.raw, options.maxRedirectHops) }.getOrNull()
        } else {
            null
        }
        val redirect = RedirectAnalyzer.analyze(parsed, redirectTrace)
        val finalUrl = redirect.finalUrl
        val redirectLayer = LayerResult(
            layer = LayerId.REDIRECT_CHECK,
            status = when {
                !options.allowNetwork -> LayerStatus.SKIPPED
                redirect.risk >= 20 -> LayerStatus.FAILED
                redirect.risk > 0 -> LayerStatus.WARNING
                else -> LayerStatus.PASSED
            },
            summary = if (!options.allowNetwork) "تم تعطيل الفحص الشبكي" else summarize(redirect.findings, redirect.risk),
            findings = redirect.findings,
            risk = redirect.risk,
            durationMs = clock() - tick,
        )
        emit(ScanEvent.LayerFinished(redirectLayer))

        tick = clock()
        emit(ScanEvent.LayerStarted(LayerId.SSL_CHECK))
        certificate = if (options.allowNetwork && parsed.usesHttps && parsed.host.isNotBlank()) {
            runCatching { probe.inspectCertificate(parsed.hostLower) }.getOrNull()
        } else {
            null
        }
        val ssl = SslAnalyzer.analyze(parsed, certificate)
        val sslLayer = LayerResult(
            layer = LayerId.SSL_CHECK,
            status = when {
                !options.allowNetwork -> LayerStatus.SKIPPED
                certificate == null && parsed.usesHttps -> LayerStatus.WARNING
                ssl.risk >= 20 -> LayerStatus.FAILED
                ssl.risk > 0 -> LayerStatus.WARNING
                else -> LayerStatus.PASSED
            },
            summary = summarize(ssl.findings, ssl.risk),
            findings = ssl.findings,
            risk = ssl.risk,
            durationMs = clock() - tick,
        )
        emit(ScanEvent.LayerFinished(sslLayer))

        tick = clock()
        emit(ScanEvent.LayerStarted(LayerId.REPUTATION_CHECK))
        hostProbe = if (options.allowNetwork && parsed.isWebScheme && parsed.host.isNotBlank()) {
            runCatching { probe.probeHost(finalUrl ?: parsed.raw) }.getOrNull()
        } else {
            null
        }
        val source = reputationSource
        val externalVerdict = if (options.allowOnlineReputation && source != null) {
            runCatching {
                val original = source.lookup(parsed.raw, options.allowExternalReputation)
                if (original?.knownBad == true || finalUrl.isNullOrBlank() || finalUrl == parsed.raw) {
                    original
                } else {
                    val destination = source.lookup(finalUrl, options.allowExternalReputation)
                    if (destination?.knownBad == true) destination else original ?: destination
                }
            }.getOrNull()
        } else {
            null
        }
        val reputation = ReputationAnalyzer.analyze(parsed, hostProbe, externalVerdict)
        val reputationLayer = LayerResult(
            layer = LayerId.REPUTATION_CHECK,
            status = statusOf(reputation.risk, false),
            summary = summarize(reputation.findings, reputation.risk),
            findings = reputation.findings,
            risk = reputation.risk,
            durationMs = clock() - tick,
        )
        emit(ScanEvent.LayerFinished(reputationLayer))

        val info = DomainAnalyzer.buildDomainInfo(parsed).copy(
            certificateIssuer = certificate?.issuer,
            certificateDaysRemaining = certificate?.daysRemaining,
            certificateValid = certificate?.valid,
        )

        emit(
            ScanEvent.Completed(
                assemble(
                    parsed = parsed,
                    layers = listOf(urlLayer, domainLayer, phishingLayer, redirectLayer, sslLayer, reputationLayer),
                    options = options,
                    startedAt = startedAt,
                    domainInfo = info,
                    finalUrl = finalUrl,
                    externalUsed = reputation.externalUsed,
                ),
            ),
        )
    }

    internal fun assemble(
        parsed: ParsedUrl,
        layers: List<LayerResult>,
        options: ScanOptions,
        startedAt: Long,
        domainInfo: DomainInfo,
        finalUrl: String?,
        externalUsed: Boolean = false,
    ): ScanReport {
        val scored = layers.filter { it.status != LayerStatus.SKIPPED }
        val overall = Scoring.overallScore(scored, fatal = layers.size == 1)
        val level = RiskLevel.fromScore(overall.score)
        val reasons = layers.flatMap { layer ->
            layer.findings
                .filter { it.severity != Severity.INFO }
                .map { it.title }
        }.distinct()

        val confidence = Scoring.confidence(
            layers = layers,
            networkAllowed = options.allowNetwork,
            externallyVerified = externalUsed,
            fatal = layers.size == 1,
        )

        return ScanReport(
            id = idFactory(),
            url = parsed.raw,
            scannedAt = startedAt,
            riskLevel = level,
            riskScore = overall.score,
            confidence = confidence,
            layers = layers,
            reasons = if (reasons.isEmpty()) listOf("لم تُرصد مؤشرات خطورة") else reasons,
            domainInfo = domainInfo.copy(
                urlLength = parsed.raw.length,
                usesHttps = parsed.usesHttps,
                isShortener = DomainAnalyzer.isShortener(domainInfo.registrableDomain),
            ),
            recommendation = Advice.forLevel(level, overall, layers),
            verdict = Verdicts.forLevel(level),
            networkUsed = options.allowNetwork,
            externalServiceUsed = externalUsed,
        )
    }

    private fun statusOf(risk: Int, fatal: Boolean): LayerStatus = when {
        fatal -> LayerStatus.FAILED
        risk >= 30 -> LayerStatus.FAILED
        risk >= 12 -> LayerStatus.WARNING
        else -> LayerStatus.PASSED
    }

    private fun summarize(findings: List<Finding>, risk: Int): String {
        val worst = findings.filter { it.severity != Severity.INFO }.maxByOrNull { it.severity.points }
        return when {
            worst != null -> worst.title
            risk == 0 -> "لا ملاحظات"
            else -> "ملاحظات بسيطة"
        }
    }
}

/** Weighted aggregation of layer risks into one verdict. */
object Scoring {

    data class Score(val score: Int, val topLayer: LayerId?)

    private val WEIGHTS: Map<LayerId, Double> = mapOf(
        LayerId.URL_ANALYSIS to 0.18,
        LayerId.DOMAIN_CHECK to 0.20,
        LayerId.PHISHING_DETECTION to 0.27,
        LayerId.REDIRECT_CHECK to 0.13,
        LayerId.SSL_CHECK to 0.12,
        LayerId.REPUTATION_CHECK to 0.10,
    )

    /** Weighted average, then lifted by the single worst layer: one critical signal is enough. */
    fun overallScore(layers: List<LayerResult>, fatal: Boolean = false): Score {
        if (layers.isEmpty()) return Score(0, null)
        if (fatal) {
            // A dangerous protocol is decisive: no other layer can clear it.
            return Score(maxOf(88, layers.maxOf { it.risk }), layers.first().layer)
        }
        val activeWeight = layers.sumOf { WEIGHTS[it.layer] ?: 0.1 }
        if (activeWeight <= 0.0) return Score(0, null)
        val weighted = layers.sumOf { (WEIGHTS[it.layer] ?: 0.1) * it.risk } / activeWeight
        val worst = layers.maxByOrNull { it.risk }
        val worstRisk = worst?.risk ?: 0
        val highLayers = layers.count { it.risk >= 40 }
        // A single 45+ layer is enough to push the whole verdict up; multiple severe layers push to CRITICAL.
        val lifted = when {
            worstRisk >= 75 && highLayers >= 2 -> maxOf(weighted, 86.0)
            worstRisk >= 60 -> maxOf(weighted, 78.0)
            worstRisk >= 40 -> maxOf(weighted, 62.0)
            worstRisk >= 30 -> maxOf(weighted, 48.0)
            // A single strong-but-not-decisive layer still deserves a warning.
            worstRisk >= 18 -> maxOf(weighted, 24.0)
            else -> weighted
        }
        return Score(lifted.toInt().coerceIn(0, 100), worst?.layer)
    }

    /**
     * Confidence is deliberately *not* derived from risk: it measures how much evidence
     * the engine gathered. Offline scans say so instead of pretending certainty.
     */
    fun confidence(
        layers: List<LayerResult>,
        networkAllowed: Boolean,
        externallyVerified: Boolean,
        fatal: Boolean,
    ): Int {
        var score = 40
        val structural = layers.count { it.layer in setOf(LayerId.URL_ANALYSIS, LayerId.DOMAIN_CHECK, LayerId.PHISHING_DETECTION) }
        score += structural * 12

        val networkLayers = layers.filter { it.layer in setOf(LayerId.REDIRECT_CHECK, LayerId.SSL_CHECK, LayerId.REPUTATION_CHECK) }
        val executed = networkLayers.count { it.status != LayerStatus.SKIPPED }
        score += executed * 5
        val sslKnown = layers.any {
            it.layer == LayerId.SSL_CHECK &&
                it.status != LayerStatus.SKIPPED &&
                it.findings.none { f -> f.title.contains("لم يُفحص") }
        }
        if (sslKnown) score += 6
        if (!networkAllowed) score -= 14
        val unavailable = networkLayers.count { it.findings.any { f -> f.title.contains("لا يستجيب") || f.title.contains("لم يتم") } }
        score -= unavailable * 4
        if (externallyVerified) score += 6
        // Decisive structural evidence (a cloned brand, a mixed-script host…
        // is strong on its own, even without any network round trip.
        if (layers.any { it.status != LayerStatus.SKIPPED && it.risk >= 40 }) score += 10
        if (fatal) score = 88
        return score.coerceIn(35, 97)
    }
}

/** Arabic security recommendations, written for humans, not for scanners. */
object Advice {
    fun forLevel(level: RiskLevel, score: Scoring.Score, layers: List<LayerResult>): String {
        val phishingHit = layers.firstOrNull { it.layer == LayerId.PHISHING_DETECTION && it.status == LayerStatus.FAILED }
        val sslBad = layers.firstOrNull { it.layer == LayerId.SSL_CHECK && it.status == LayerStatus.FAILED }
        val redirectBad = layers.firstOrNull { it.layer == LayerId.REDIRECT_CHECK && it.status == LayerStatus.FAILED }

        return when (level) {
            RiskLevel.CRITICAL -> when {
                phishingHit != null && sslBad != null ->
                    "لا تفتح الرابط ولا تُدخل أي بيانات. اجمع بين انتحال العلامة وخلل في الشهادة، وهو نمط تصيّد مؤكد. أبلغ الجهة الرسمية عبر قناتها المعروفة، واحذف الرسالة التي وصل منها الرابط."
                phishingHit != null ->
                    "لا تفتح الرابط. المؤشرات تدل على صفحة تصيّد تنتحل علامة معروفة. افتح الموقع الرسمي بكتابته يدويًا، وغيّر كلمة المرور إن كنت أدخلتها سابقًا."
                sslBad != null ->
                    "لا تُدخل أي بيانات: اتصال الموقع غير آمن أو شهادته غير صالحة. أغلق الصفحة وتحقّق من العنوان الرسمي للخدمة."
                redirectBad != null ->
                    "الرابط يقود إلى وجهة مختلفة خطرة. لا تتابع التحويل، وافتح الخدمة من تطبيقها الرسمي."
                else ->
                    "درجة الخطورة حرجة. لا تفتح الرابط ولا تشاركه، وأبلغ عنه إن وصل عبر رسالة أو بريد."
            }
            RiskLevel.HIGH ->
                "تجنّب فتح الرابط في متصفحك الأساسي. إن كان لا بد من التحقق، افتح الموقع الرسمي مباشرة من التطبيق أو بكتابة العنوان يدويًا، ولا تُدخل كلمة مرور أو رمز تحقق."
            RiskLevel.MEDIUM ->
                "تعامل مع الرابط بحذر: لا تُدخل بيانات دخول أو بطاقة قبل التأكد من الجهة المُرسلة عبر قناة مستقلة. راجع النطاق الفعلي قبل المتابعة."
            RiskLevel.LOW ->
                "المؤشرات محدودة لكنها ليست منعدمة. تأكد من مصدر الرابط قبل مشاركته، وفضلًا لا تُدخل بيانات حساسة إلا في التطبيقات الرسمية."
            RiskLevel.SAFE ->
                "لا تُظهر الفحوصات الحالية مؤشرات خطورة. تذكّر أن غياب التحذيرات ليس دليلًا قاطعًا على الأمان، وأن HTTPS وحده لا يضمن صدق الموقع."
        }
    }
}

object Verdicts {
    fun forLevel(level: RiskLevel): String = when (level) {
        RiskLevel.SAFE -> "الرابط يبدو آمنًا"
        RiskLevel.LOW -> "الرابط مشبوه بدرجة بسيطة"
        RiskLevel.MEDIUM -> "الرابط مشبوه"
        RiskLevel.HIGH -> "الرابط خطير على الأرجح"
        RiskLevel.CRITICAL -> "الرابط خطر — تصيّد محتمل"
    }
}

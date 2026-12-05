package com.f0uri.linkguard.engine.protection

import com.f0uri.linkguard.engine.ParsedUrl
import com.f0uri.linkguard.engine.ScanEngine
import com.f0uri.linkguard.engine.ScanOptions
import com.f0uri.linkguard.engine.model.DomainInfo
import com.f0uri.linkguard.engine.model.RiskLevel
import com.f0uri.linkguard.engine.model.ScanEvent
import com.f0uri.linkguard.engine.model.ScanReport
import com.f0uri.linkguard.engine.net.OfflineProbe
import java.util.UUID
import kotlinx.coroutines.runBlocking

/**
 * Pre-open protection. Before LinkGuard hands a link to the browser it runs the scan
 * and decides whether an interstitial warning is required.
 */
object BrowserGuard {

    data class Decision(
        val report: ScanReport,
        val shouldWarn: Boolean,
        val reason: String?,
    )

    fun decide(report: ScanReport, warnOnlyDangerous: Boolean): Decision {
        val warn = if (warnOnlyDangerous) {
            report.riskLevel.isDangerous
        } else {
            report.riskLevel.score >= RiskLevel.LOW.score
        }
        val reason = report.reasons.firstOrNull()
        return Decision(report, warn, reason)
    }

    /**
     * Structural-only report used when the full engine cannot run. The verdict
     * explicitly states that the check was partial instead of pretending certainty.
     */
    fun fallbackReport(url: String, networkAllowed: Boolean = false): ScanReport = runBlocking<ScanReport> {
        val parsed = ParsedUrl.parse(url)
        val engine = ScanEngine(OfflineProbe)
        var report: ScanReport? = null
        engine.scan(url, ScanOptions(allowNetwork = networkAllowed)).collect { event ->
            if (event is ScanEvent.Completed) report = event.report
        }
        report ?: ScanReport(
            id = UUID.randomUUID().toString(),
            url = url,
            scannedAt = System.currentTimeMillis(),
            riskLevel = RiskLevel.MEDIUM,
            riskScore = 40,
            confidence = 40,
            layers = emptyList(),
            reasons = listOf("تعذّر إكمال الفحص"),
            domainInfo = DomainInfo(host = parsed.hostLower, registrableDomain = parsed.hostLower),
            recommendation = "تعذّر إكمال الفحص الآلي. لا تُدخل بيانات حساسة قبل التأكد من مصدر الرابط.",
            verdict = "تعذّر التحقق الكامل",
            networkUsed = networkAllowed,
        )
    }
}

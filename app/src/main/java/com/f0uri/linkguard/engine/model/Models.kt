package com.f0uri.linkguard.engine.model

/**
 * Levels shown to the user. The scale is deliberately blunt: an app that protects
 * people must never hide behind nuance.
 */
enum class RiskLevel(val score: Int) {
    SAFE(0),
    LOW(1),
    MEDIUM(2),
    HIGH(3),
    CRITICAL(4);

    val isDangerous: Boolean get() = this == HIGH || this == CRITICAL

    companion object {
        /** Maps an aggregated 0..100 risk score to a level. */
        fun fromScore(score: Int): RiskLevel = when {
            score >= 80 -> CRITICAL
            score >= 60 -> HIGH
            score >= 40 -> MEDIUM
            score >= 20 -> LOW
            else -> SAFE
        }
    }
}

/** Severity of a single finding; points feed the weighted risk score. */
enum class Severity(val points: Int) {
    INFO(0),
    LOW(6),
    MEDIUM(16),
    HIGH(30),
    CRITICAL(45),
}

/** The six on-device layers of the LinkGuard engine, in execution order. */
enum class LayerId {
    URL_ANALYSIS,
    DOMAIN_CHECK,
    PHISHING_DETECTION,
    REDIRECT_CHECK,
    SSL_CHECK,
    REPUTATION_CHECK,
}

enum class LayerStatus {
    PASSED,
    WARNING,
    FAILED,
    SKIPPED,
}

/** One human-readable observation produced by a layer. */
data class Finding(
    val title: String,
    val detail: String,
    val severity: Severity = Severity.INFO,
)

/** Result of a single layer. */
data class LayerResult(
    val layer: LayerId,
    val status: LayerStatus,
    val summary: String,
    val findings: List<Finding> = emptyList(),
    val risk: Int = 0,
    val durationMs: Long = 0L,
) {
    val isProblem: Boolean get() = status == LayerStatus.WARNING || status == LayerStatus.FAILED
}

/** Everything the report screen knows about the host. */
data class DomainInfo(
    val host: String = "",
    val registrableDomain: String = "",
    val tld: String = "",
    val scheme: String = "",
    val port: Int = -1,
    val isIpLiteral: Boolean = false,
    val isPunycode: Boolean = false,
    val subdomainCount: Int = 0,
    val urlLength: Int = 0,
    val pathDepth: Int = 0,
    val queryParamCount: Int = 0,
    val usesHttps: Boolean = false,
    val isShortener: Boolean = false,
    val certificateIssuer: String? = null,
    val certificateDaysRemaining: Int? = null,
    val certificateValid: Boolean? = null,
) {
    val displayDomain: String get() = registrableDomain.ifBlank { host }
}

/** The full scan result persisted to history. */
data class ScanReport(
    val id: String,
    val url: String,
    val scannedAt: Long,
    val riskLevel: RiskLevel,
    val riskScore: Int,
    val confidence: Int,
    val layers: List<LayerResult>,
    val reasons: List<String>,
    val domainInfo: DomainInfo,
    val recommendation: String,
    val verdict: String,
    val networkUsed: Boolean = false,
    val externalServiceUsed: Boolean = false,
) {
    val durationMs: Long get() = layers.sumOf { it.durationMs }

    fun riskLabel(): String = when (riskLevel) {
        RiskLevel.SAFE -> "آمن"
        RiskLevel.LOW -> "خطورة منخفضة"
        RiskLevel.MEDIUM -> "خطورة متوسطة"
        RiskLevel.HIGH -> "خطورة عالية"
        RiskLevel.CRITICAL -> "خطورة حرجة"
    }
}

/** Reason the scan could not run at all. */
sealed interface ScanEvent {
    data class LayerStarted(val layer: LayerId) : ScanEvent
    data class LayerFinished(val result: LayerResult) : ScanEvent
    data class Completed(val report: ScanReport) : ScanEvent
    data class Failed(val message: String) : ScanEvent
}

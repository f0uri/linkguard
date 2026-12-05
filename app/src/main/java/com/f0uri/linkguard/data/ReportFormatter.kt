package com.f0uri.linkguard.data

import com.f0uri.linkguard.engine.model.LayerId
import com.f0uri.linkguard.engine.model.LayerStatus
import com.f0uri.linkguard.engine.model.ScanReport
import com.f0uri.linkguard.engine.model.Severity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Turns a report into shareable, copy-paste friendly Arabic text. */
object ReportFormatter {

    private val dateFormat = SimpleDateFormat("d MMM yyyy — HH:mm", Locale("ar"))

    fun formatDate(timestamp: Long): String = dateFormat.format(Date(timestamp))

    fun riskLabel(report: ScanReport): String = report.riskLabel()

    fun copyText(report: ScanReport): String = buildString {
        appendLine("🛡️ تقرير LinkGuard Premium")
        appendLine("─────────────────────")
        appendLine("الرابط: ${report.url}")
        appendLine("الحكم: ${report.verdict}")
        appendLine("مستوى الخطورة: ${report.riskLabel()} (${report.riskScore}/100)")
        appendLine("درجة الثقة: ${report.confidence}%")
        appendLine("تاريخ الفحص: ${formatDate(report.scannedAt)}")
        appendLine()
        appendLine("معلومات النطاق:")
        appendLine("• النطاق المسجّل: ${report.domainInfo.displayDomain}")
        appendLine("• الامتداد: ${report.domainInfo.tld.ifBlank { "—" }}")
        appendLine("• التشفير: ${if (report.domainInfo.usesHttps) "HTTPS" else "HTTP غير مشفّر"}")
        report.domainInfo.certificateIssuer?.let { appendLine("• الشهادة: $it") }
        appendLine("• طول الرابط: ${report.domainInfo.urlLength} حرفًا")
        appendLine()
        if (report.reasons.isNotEmpty()) {
            appendLine("أسباب الاشتباه:")
            report.reasons.forEach { appendLine("• $it") }
            appendLine()
        }
        appendLine("نتائج الطبقات:")
        report.layers.forEach { layer ->
            val status = when (layer.status) {
                LayerStatus.PASSED -> "سليم"
                LayerStatus.WARNING -> "تحذير"
                LayerStatus.FAILED -> "فشل"
                LayerStatus.SKIPPED -> "متخطّى"
            }
            appendLine("• ${layerName(layer.layer)}: $status — ${layer.summary}")
        }
        appendLine()
        appendLine("توصية أمنية:")
        appendLine(report.recommendation)
        appendLine()
        appendLine("تنبيه: HTTPS لا يعني أن الموقع صادق، وغياب التحذيرات ليس دليلًا قاطعًا على الأمان.")
        appendLine("— LinkGuard · Scan. Detect. Stay Safe.")
    }

    fun layerName(id: LayerId): String = when (id) {
        LayerId.URL_ANALYSIS -> "تحليل الرابط"
        LayerId.DOMAIN_CHECK -> "فحص النطاق"
        LayerId.PHISHING_DETECTION -> "كشف التصيّد"
        LayerId.REDIRECT_CHECK -> "تتبع التحويلات"
        LayerId.SSL_CHECK -> "شهادة SSL"
        LayerId.REPUTATION_CHECK -> "السمعة"
    }

    fun layerIndex(id: LayerId): Int = when (id) {
        LayerId.URL_ANALYSIS -> 1
        LayerId.DOMAIN_CHECK -> 2
        LayerId.PHISHING_DETECTION -> 3
        LayerId.REDIRECT_CHECK -> 4
        LayerId.SSL_CHECK -> 5
        LayerId.REPUTATION_CHECK -> 6
    }

    fun severityLabel(severity: Severity): String = when (severity) {
        Severity.INFO -> "معلومة"
        Severity.LOW -> "منخفض"
        Severity.MEDIUM -> "متوسط"
        Severity.HIGH -> "عالٍ"
        Severity.CRITICAL -> "حرج"
    }
}

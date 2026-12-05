package com.f0uri.linkguard.ui.report

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.f0uri.linkguard.data.ReportFormatter
import com.f0uri.linkguard.engine.model.Finding
import com.f0uri.linkguard.engine.model.LayerId
import com.f0uri.linkguard.engine.model.LayerResult
import com.f0uri.linkguard.engine.model.LayerStatus
import com.f0uri.linkguard.engine.model.RiskLevel
import com.f0uri.linkguard.engine.model.ScanReport
import com.f0uri.linkguard.engine.model.Severity
import com.f0uri.linkguard.ui.components.GlassActionButton
import com.f0uri.linkguard.ui.components.GlassCard
import com.f0uri.linkguard.ui.components.GlassPill
import com.f0uri.linkguard.ui.components.HairlineDivider
import com.f0uri.linkguard.ui.components.InfoRow
import com.f0uri.linkguard.ui.components.LgIcons
import com.f0uri.linkguard.ui.components.MetricBar
import com.f0uri.linkguard.ui.components.ScreenHeader
import com.f0uri.linkguard.ui.components.SectionTitle
import com.f0uri.linkguard.ui.theme.CriticalRed
import com.f0uri.linkguard.ui.theme.EmeraldNeon
import com.f0uri.linkguard.ui.theme.GlassBorder
import com.f0uri.linkguard.ui.theme.IceBlue
import com.f0uri.linkguard.ui.theme.MediumAmber
import com.f0uri.linkguard.ui.theme.TextPrimary
import com.f0uri.linkguard.ui.theme.TextSecondary
import com.f0uri.linkguard.ui.theme.TextTertiary
import com.f0uri.linkguard.ui.theme.color

/** Full scan report: verdict, risk, confidence, reasons, domain facts and advice. */
@Composable
fun ReportScreen(
    report: ScanReport,
    onBack: () -> Unit,
    onRescan: () -> Unit,
    onShare: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    var confirmOpen by remember { mutableStateOf(false) }
    var expandedLayer by remember { mutableStateOf<LayerId?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ScreenHeader(
                title = "تقرير الفحص",
                subtitle = "LinkGuard Premium",
                onBack = onBack,
                trailing = {
                    GlassPill(color = if (report.networkUsed) EmeraldNeon else MediumAmber) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (report.networkUsed) LgIcons.Bolt else LgIcons.Shield,
                                contentDescription = null,
                                tint = if (report.networkUsed) EmeraldNeon else MediumAmber,
                                modifier = Modifier.size(10.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (report.networkUsed) "فحص كامل" else "على الجهاز",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (report.networkUsed) EmeraldNeon else MediumAmber,
                            )
                        }
                    }
                },
            )
        }

        item { VerdictCard(report) }

        item { MetricsCard(report) }

        item {
            Text(
                text = report.url,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = FontFamily.Monospace,
                    textDirection = TextDirection.Ltr,
                ),
                color = TextSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.3f))
                    .padding(10.dp),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }

        item { ReasonsCard(report) }

        item { DomainInfoCard(report) }

        item {
            SectionTitle(title = "نتائج الطبقات", subtitle = "اضغط على طبقة لعرض تفاصيلها")
        }

        items(report.layers.size) { index ->
            val layer = report.layers[index]
            LayerCard(
                layer = layer,
                index = index + 1,
                expanded = expandedLayer == layer.layer,
                onClick = {
                    expandedLayer = if (expandedLayer == layer.layer) null else layer.layer
                },
            )
        }

        item { AdviceCard(report) }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassActionButton(
                    text = if (copied) "تم النسخ" else "نسخ التقرير",
                    icon = if (copied) LgIcons.Check else LgIcons.Copy,
                    accent = if (copied) EmeraldNeon else IceBlue,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        clipboard.setText(AnnotatedString(ReportFormatter.copyText(report)))
                        copied = true
                    },
                )
                GlassActionButton(
                    text = "مشاركة",
                    icon = LgIcons.Share,
                    modifier = Modifier.weight(0.7f),
                    onClick = { onShare(ReportFormatter.copyText(report)) },
                )
                GlassActionButton(
                    text = "إعادة الفحص",
                    icon = LgIcons.Radar,
                    modifier = Modifier.weight(0.8f),
                    onClick = onRescan,
                )
            }
        }

        item {
            GlassActionButton(
                text = if (report.riskLevel.isDangerous) "فتح الرابط (محظور افتراضيًا)" else "فتح الرابط",
                icon = LgIcons.Globe,
                accent = if (report.riskLevel.isDangerous) CriticalRed else EmeraldNeon,
                modifier = Modifier.fillMaxWidth(),
                height = 50.dp,
                onClick = {
                    if (report.riskLevel.isDangerous) confirmOpen = true
                    else context.safeOpen(report.url)
                },
            )
        }

        item {
            Text(
                text = "HTTPS وحده لا يعني أن الموقع صادق، وغياب التحذيرات ليس دليلًا قاطعًا على الأمان. تحقّق دائمًا من مصدر الرابط قبل إدخال بياناتك.",
                style = MaterialTheme.typography.bodySmall,
                color = TextTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            )
        }
    }

    if (confirmOpen) {
        DangerousOpenDialog(
            onDismiss = { confirmOpen = false },
            onConfirm = {
                confirmOpen = false
                context.safeOpen(report.url)
            },
        )
    }
}

@Composable
private fun VerdictCard(report: ScanReport) {
    val accent = report.riskLevel.color()
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        glow = accent,
        glowAlpha = 0.28f,
        padding = PaddingValues(20.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(accent.copy(alpha = 0.32f), accent.copy(alpha = 0.06f)),
                        ),
                    )
                    .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = when (report.riskLevel) {
                        RiskLevel.SAFE, RiskLevel.LOW -> LgIcons.ShieldCheck
                        RiskLevel.MEDIUM -> LgIcons.Warning
                        else -> LgIcons.Block
                    },
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = report.verdict,
                style = MaterialTheme.typography.headlineMedium,
                color = accent,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "مستوى الخطورة: ${report.riskLabel()}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RiskChip(label = "آمن", active = report.riskLevel == RiskLevel.SAFE, color = Color(0xFF2BFFA6))
                RiskChip(label = "متوسط", active = report.riskLevel == RiskLevel.MEDIUM, color = MediumAmber)
                RiskChip(label = "عالي", active = report.riskLevel == RiskLevel.HIGH, color = Color(0xFFFF8A3D))
                RiskChip(label = "حرج", active = report.riskLevel == RiskLevel.CRITICAL, color = CriticalRed)
            }
        }
    }
}

@Composable
private fun RiskChip(label: String, active: Boolean, color: Color) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (active) color.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.03f))
            .border(1.dp, if (active) color.copy(alpha = 0.7f) else GlassBorder, shape)
            .padding(horizontal = 12.dp, vertical = 5.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) color else TextTertiary,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun MetricsCard(report: ScanReport) {
    GlassCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(18.dp)) {
        Column {
            MetricBar(
                value = report.riskScore / 100f,
                color = report.riskLevel.color(),
                label = "درجة الخطورة",
                valueLabel = "${report.riskScore}/100",
            )
            Spacer(Modifier.height(14.dp))
            MetricBar(
                value = report.confidence / 100f,
                color = IceBlue,
                label = "درجة الثقة",
                valueLabel = "${report.confidence}%",
            )
            Spacer(Modifier.height(12.dp))
            HairlineDivider()
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = LgIcons.History,
                    contentDescription = null,
                    tint = TextTertiary,
                    modifier = Modifier.size(12.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "تاريخ الفحص: ${ReportFormatter.formatDate(report.scannedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${report.layers.size} طبقات · ${report.durationMs} م.ث",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary,
                )
            }
        }
    }
}

@Composable
private fun ReasonsCard(report: ScanReport) {
    GlassCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(18.dp)) {
        Column {
            SectionTitle(title = "أسباب الاشتباه", subtitle = if (report.reasons.isEmpty()) "لا مؤشرات" else "${report.reasons.size} مؤشرات")
            Spacer(Modifier.height(12.dp))
            if (report.reasons.isEmpty()) {
                Text(
                    text = "لم تُرصد مؤشرات اشتباه في هذا الرابط.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            } else {
                report.reasons.forEachIndexed { index, reason ->
                    if (index > 0) Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(report.riskLevel.color()),
                        )
                        Spacer(Modifier.width(9.dp))
                        Text(
                            text = reason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DomainInfoCard(report: ScanReport) {
    val info = report.domainInfo
    GlassCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(18.dp)) {
        Column {
            SectionTitle(title = "معلومات النطاق", subtitle = "ما يختبئ خلف الرابط")
            Spacer(Modifier.height(12.dp))
            InfoRow(
                label = "النطاق المسجّل",
                value = info.displayDomain.ifBlank { "—" },
                mono = true,
                valueColor = EmeraldNeon,
            )
            InfoRow(label = "المضيف الكامل", value = info.host.ifBlank { "—" }, mono = true)
            InfoRow(label = "الامتداد", value = info.tld.ifBlank { "—" }, mono = true)
            InfoRow(
                label = "التشفير",
                value = when {
                    !info.usesHttps -> "HTTP — غير مشفّر"
                    info.certificateValid == true -> "HTTPS — شهادة صالحة"
                    info.certificateValid == false -> "HTTPS — شهادة غير صالحة"
                    else -> "HTTPS — لم يتم التحقق"
                },
                valueColor = when {
                    !info.usesHttps -> CriticalRed
                    info.certificateValid == true -> EmeraldNeon
                    info.certificateValid == false -> CriticalRed
                    else -> MediumAmber
                },
            )
            info.certificateIssuer?.let {
                InfoRow(label = "جهة الإصدار", value = it)
            }
            info.certificateDaysRemaining?.let {
                InfoRow(
                    label = "صلاحية الشهادة",
                    value = if (it >= 0) "$it يومًا" else "منتهية منذ ${-it} يومًا",
                    valueColor = if (it in 0..14) MediumAmber else TextPrimary,
                )
            }
            InfoRow(label = "نطاقات فرعية", value = "${info.subdomainCount}", mono = true)
            InfoRow(label = "طول الرابط", value = "${info.urlLength} حرفًا", mono = true)
            if (info.isIpLiteral || info.isPunycode || info.isShortener) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (info.isIpLiteral) Flag("عنوان IP", CriticalRed)
                    if (info.isPunycode) Flag("Punycode", MediumAmber)
                    if (info.isShortener) Flag("مُقصّر", MediumAmber)
                }
            }
        }
    }
}

@Composable
private fun Flag(text: String, color: Color) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.35f), shape)
            .padding(horizontal = 7.dp, vertical = 3.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

@Composable
private fun LayerCard(
    layer: LayerResult,
    index: Int,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val accent = layer.status.color()
    GlassCard(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        padding = PaddingValues(14.dp),
        glow = if (expanded) accent else null,
        glowAlpha = 0.12f,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.1f))
                        .border(1.dp, accent.copy(alpha = 0.22f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = LgIcons.forLayer(layer.layer),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Spacer(Modifier.width(11.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "$index. ${ReportFormatter.layerName(layer.layer)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                    }
                    Text(
                        text = layer.summary,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = when (layer.status) {
                        LayerStatus.PASSED -> "سليم"
                        LayerStatus.WARNING -> "تحذير"
                        LayerStatus.FAILED -> "فشل"
                        LayerStatus.SKIPPED -> "متخطّى"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HairlineDivider()
                    Spacer(Modifier.height(10.dp))
                    layer.findings.forEachIndexed { i, finding ->
                        if (i > 0) Spacer(Modifier.height(10.dp))
                        FindingRow(finding)
                    }
                }
            }
        }
    }
}

@Composable
private fun FindingRow(finding: Finding) {
    val accent = finding.severity.color()
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .padding(top = 5.dp)
                .size(6.dp)
                .clip(RoundedCornerShape(50))
                .background(accent),
        )
        Spacer(Modifier.width(9.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = finding.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                )
                if (finding.severity != Severity.INFO) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = ReportFormatter.severityLabel(finding.severity),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                }
            }
            Text(
                text = finding.detail,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
    }
}

@Composable
private fun AdviceCard(report: ScanReport) {
    val accent = report.riskLevel.color()
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        glow = accent,
        glowAlpha = 0.18f,
        padding = PaddingValues(18.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = LgIcons.ShieldCheck,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "توصية أمنية",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = report.recommendation,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
            )
        }
    }
}

@Composable
private fun DangerousOpenDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        GlassCard(padding = PaddingValues(22.dp), glow = CriticalRed, glowAlpha = 0.3f) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = LgIcons.Warning,
                    contentDescription = null,
                    tint = CriticalRed,
                    modifier = Modifier.size(30.dp),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "فتح رابط خطر؟",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "هذا الرابط مصنّف كخطر. قد تؤدي متابعته إلى صفحة تصيّد تسرق بياناتك أو إلى تنزيل برمجية خبيثة.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassActionButton(
                        text = "إلغاء",
                        accent = EmeraldNeon,
                        modifier = Modifier.weight(1f),
                        onClick = onDismiss,
                    )
                    GlassActionButton(
                        text = "فتح على مسؤوليتي",
                        accent = CriticalRed,
                        modifier = Modifier.weight(1.4f),
                        onClick = onConfirm,
                    )
                }
            }
        }
    }
}

private fun Context.safeOpen(url: String) {
    val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
    runCatching {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

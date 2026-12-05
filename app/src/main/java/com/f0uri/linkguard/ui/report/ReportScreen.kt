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
import com.f0uri.linkguard.ui.components.NeonScanButton
import com.f0uri.linkguard.ui.components.ScreenHeader
import com.f0uri.linkguard.ui.components.SectionTitle
import com.f0uri.linkguard.ui.theme.CriticalRed
import com.f0uri.linkguard.ui.theme.GoldLight
import com.f0uri.linkguard.ui.theme.GoldPrimary
import com.f0uri.linkguard.ui.theme.HighOrange
import com.f0uri.linkguard.ui.theme.LocalLinkGuardPalette
import com.f0uri.linkguard.ui.theme.SafeGreen
import com.f0uri.linkguard.ui.theme.color

/** Shown when the user opens the Report tab before running any scan. */
@Composable
fun EmptyReportScreen(
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLinkGuardPalette.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ScreenHeader(
            title = "تقرير الفحص",
            subtitle = "تفاصيل آخر رابط تم فحصه",
        )
        GlassCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(28.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(GoldPrimary.copy(alpha = 0.14f))
                        .border(1.dp, GoldPrimary.copy(alpha = 0.36f), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = LgIcons.Report,
                        contentDescription = null,
                        tint = palette.goldIcon,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "لا يوجد تقرير معروض حاليًا",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.ink,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "انتقل إلى الرئيسية وأدخل رابطًا لعرض مستوى الخطورة، درجة الثقة، أسباب الاشتباه، ومعلومات النطاق.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))
                NeonScanButton(
                    text = "بدء فحص رابط جديد",
                    icon = LgIcons.ShieldCheck,
                    onClick = onGoHome,
                )
            }
        }
    }
}

/** Full scan report: verdict, risk, confidence, reasons, domain facts, scan date, and security advice. */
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
    val palette = LocalLinkGuardPalette.current
    var copied by remember { mutableStateOf(false) }
    var confirmOpen by remember { mutableStateOf(false) }
    var expandedLayer by remember { mutableStateOf<LayerId?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        item {
            ScreenHeader(
                title = "تقرير الفحص",
                subtitle = "تحليل مفصّل للرابط · ست طبقات",
                onBack = onBack,
                trailing = {
                    GlassPill(color = GoldPrimary) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (report.networkUsed) LgIcons.Bolt else LgIcons.Shield,
                                contentDescription = null,
                                tint = palette.goldText,
                                modifier = Modifier.size(11.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (report.networkUsed) "فحص كامل" else "على الجهاز",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.goldText,
                            )
                        }
                    }
                },
            )
        }

        item { VerdictCard(report) }

        item { MetricsCard(report) }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.inputBg)
                    .border(1.dp, palette.inputBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Text(
                    text = report.url,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Monospace,
                        textDirection = TextDirection.Ltr,
                    ),
                    color = palette.ink,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        item { ReasonsCard(report) }

        item { DomainInfoCard(report) }

        item {
            SectionTitle(title = "نتائج الطبقات الست", subtitle = "اضغط على أي طبقة لعرض تفاصيل الفحص")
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassActionButton(
                    text = if (copied) "تم النسخ" else "نسخ التقرير",
                    icon = if (copied) LgIcons.Check else LgIcons.Copy,
                    accent = if (copied) SafeGreen else GoldLight,
                    modifier = Modifier.weight(1.05f),
                    onClick = {
                        clipboard.setText(AnnotatedString(ReportFormatter.copyText(report)))
                        copied = true
                    },
                )
                GlassActionButton(
                    text = "مشاركة",
                    icon = LgIcons.Share,
                    modifier = Modifier.weight(0.8f),
                    onClick = { onShare(ReportFormatter.copyText(report)) },
                )
                GlassActionButton(
                    text = "إعادة الفحص",
                    icon = LgIcons.Radar,
                    modifier = Modifier.weight(0.95f),
                    onClick = onRescan,
                )
            }
        }

        item {
            if (report.riskLevel.isDangerous) {
                GlassActionButton(
                    text = "فتح الرابط (محظور افتراضيًا)",
                    icon = LgIcons.Globe,
                    accent = CriticalRed,
                    modifier = Modifier.fillMaxWidth(),
                    height = 52.dp,
                    onClick = { confirmOpen = true },
                )
            } else {
                NeonScanButton(
                    text = "فتح الرابط في المتصفح",
                    icon = LgIcons.Globe,
                    onClick = { context.safeOpen(report.url) },
                )
            }
        }

        item {
            Text(
                text = "HTTPS وحده ليس دليل أمان، وغياب التحذيرات ليس دليل أمان قاطعًا. تحقّق دائمًا من مصدر الرابط قبل إدخال بياناتك.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkTertiary,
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
    val palette = LocalLinkGuardPalette.current
    val accent = report.riskLevel.color()
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        glow = accent,
        glowAlpha = 0.25f,
        padding = PaddingValues(20.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(accent.copy(alpha = 0.30f), accent.copy(alpha = 0.06f)),
                        ),
                    )
                    .border(1.dp, accent.copy(alpha = 0.52f), RoundedCornerShape(20.dp)),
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
                color = palette.inkSecondary,
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RiskChip(
                    label = "آمن",
                    active = report.riskLevel == RiskLevel.SAFE || report.riskLevel == RiskLevel.LOW,
                    color = SafeGreen,
                )
                RiskChip(label = "متوسط", active = report.riskLevel == RiskLevel.MEDIUM, color = GoldLight)
                RiskChip(label = "عالٍ", active = report.riskLevel == RiskLevel.HIGH, color = HighOrange)
                RiskChip(label = "حرج", active = report.riskLevel == RiskLevel.CRITICAL, color = CriticalRed)
            }
        }
    }
}

@Composable
private fun RiskChip(label: String, active: Boolean, color: Color) {
    val palette = LocalLinkGuardPalette.current
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (active) color.copy(alpha = 0.18f) else palette.inputBg)
            .border(1.dp, if (active) color.copy(alpha = 0.72f) else palette.line, shape)
            .padding(horizontal = 12.dp, vertical = 5.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) color else palette.inkTertiary,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
        )
    }
}

@Composable
private fun MetricsCard(report: ScanReport) {
    val palette = LocalLinkGuardPalette.current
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
                color = palette.goldText,
                label = "درجة الثقة",
                valueLabel = "${report.confidence}%",
            )
            Spacer(Modifier.height(12.dp))
            HairlineDivider(modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = LgIcons.History,
                    contentDescription = null,
                    tint = palette.goldIcon,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "تاريخ الفحص: ${ReportFormatter.formatDate(report.scannedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkSecondary,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${report.layers.size} طبقات · ${report.durationMs} م.ث",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkTertiary,
                )
            }
        }
    }
}

@Composable
private fun ReasonsCard(report: ScanReport) {
    val palette = LocalLinkGuardPalette.current
    GlassCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(18.dp)) {
        Column {
            SectionTitle(
                title = "أسباب الاشتباه",
                subtitle = if (report.reasons.isEmpty()) "لا توجد مؤشرات" else "${report.reasons.size} مؤشرات مرصودة",
            )
            Spacer(Modifier.height(12.dp))
            if (report.reasons.isEmpty()) {
                Text(
                    text = "لم تُرصد مؤشرات اشتباه في هذا الرابط.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary,
                )
            } else {
                report.reasons.forEachIndexed { index, reason ->
                    if (index > 0) Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .padding(top = 7.dp)
                                .size(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(report.riskLevel.color()),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = reason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.ink,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DomainInfoCard(report: ScanReport) {
    val palette = LocalLinkGuardPalette.current
    val info = report.domainInfo
    GlassCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(18.dp)) {
        Column {
            SectionTitle(title = "معلومات النطاق", subtitle = "الهوية الفعلية للنطاق والرابط")
            Spacer(Modifier.height(12.dp))
            InfoRow(
                label = "النطاق المسجّل",
                value = info.displayDomain.ifBlank { "—" },
                mono = true,
                valueColor = palette.goldText,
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
                    info.certificateValid == true -> SafeGreen
                    info.certificateValid == false -> CriticalRed
                    else -> GoldLight
                },
            )
            info.certificateIssuer?.let {
                InfoRow(label = "جهة الإصدار", value = it)
            }
            info.certificateDaysRemaining?.let {
                InfoRow(
                    label = "صلاحية الشهادة",
                    value = if (it >= 0) "$it يومًا" else "منتهية منذ ${-it} يومًا",
                    valueColor = if (it in 0..14) GoldLight else palette.ink,
                )
            }
            InfoRow(label = "نطاقات فرعية", value = "${info.subdomainCount}", mono = true)
            InfoRow(label = "طول الرابط", value = "${info.urlLength} حرفًا", mono = true)
            if (info.isIpLiteral || info.isPunycode || info.isShortener) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (info.isIpLiteral) Flag("عنوان IP", CriticalRed)
                    if (info.isPunycode) Flag("Punycode", GoldLight)
                    if (info.isShortener) Flag("رابط مُختصر", GoldLight)
                }
            }
        }
    }
}

@Composable
private fun Flag(text: String, color: Color) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.36f), shape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun LayerCard(
    layer: LayerResult,
    index: Int,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalLinkGuardPalette.current
    val accent = layer.status.color()
    GlassCard(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        padding = PaddingValues(14.dp),
        glow = if (expanded) accent else null,
        glowAlpha = 0.14f,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(accent.copy(alpha = 0.13f))
                        .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(11.dp)),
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
                    Text(
                        text = "$index. ${ReportFormatter.layerName(layer.layer)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.ink,
                    )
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
                    fontWeight = FontWeight.Bold,
                    color = accent,
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HairlineDivider(modifier = Modifier.fillMaxWidth())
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
    val palette = LocalLinkGuardPalette.current
    val accent = finding.severity.color()
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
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
                    color = palette.ink,
                )
                if (finding.severity != Severity.INFO) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = ReportFormatter.severityLabel(finding.severity),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                    )
                }
            }
            Text(
                text = finding.detail,
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary,
            )
        }
    }
}

@Composable
private fun AdviceCard(report: ScanReport) {
    val palette = LocalLinkGuardPalette.current
    val accent = if (report.riskLevel.isDangerous) report.riskLevel.color() else GoldPrimary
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
                    tint = if (report.riskLevel.isDangerous) accent else palette.goldIcon,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "التوصية الأمنية",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink,
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = report.recommendation,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.inkSecondary,
            )
        }
    }
}

@Composable
private fun DangerousOpenDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    val palette = LocalLinkGuardPalette.current
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        GlassCard(padding = PaddingValues(22.dp), glow = CriticalRed, glowAlpha = 0.3f) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = LgIcons.Warning,
                    contentDescription = null,
                    tint = CriticalRed,
                    modifier = Modifier.size(32.dp),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "فتح رابط خطر؟",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.ink,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "هذا الرابط مصنّف كخطر. قد تؤدي متابعته إلى صفحة تصيّد تسرق بياناتك أو إلى تنزيل برمجية خبيثة.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassActionButton(
                        text = "إلغاء",
                        accent = GoldLight,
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

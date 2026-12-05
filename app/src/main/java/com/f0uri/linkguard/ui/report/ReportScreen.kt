package com.f0uri.linkguard.ui.report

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.linkguard.data.ReportFormatter
import com.f0uri.linkguard.engine.model.Finding
import com.f0uri.linkguard.engine.model.LayerId
import com.f0uri.linkguard.engine.model.LayerResult
import com.f0uri.linkguard.engine.model.LayerStatus
import com.f0uri.linkguard.engine.model.RiskLevel
import com.f0uri.linkguard.engine.model.ScanReport
import com.f0uri.linkguard.engine.model.Severity
import com.f0uri.linkguard.ui.components.GhostButton
import com.f0uri.linkguard.ui.components.GitBuildBadgeTone
import com.f0uri.linkguard.ui.components.GitBuildRowIcon
import com.f0uri.linkguard.ui.components.GitBuildSectionHeader
import com.f0uri.linkguard.ui.components.GitBuildStatusBadge
import com.f0uri.linkguard.ui.components.GlassCard
import com.f0uri.linkguard.ui.components.GlassSoftCard
import com.f0uri.linkguard.ui.components.LgIcons
import com.f0uri.linkguard.ui.components.arabicTitle
import com.f0uri.linkguard.ui.components.arabicSubtitle
import com.f0uri.linkguard.ui.components.riskLabelText
import com.f0uri.linkguard.ui.components.riskSummaryText
import com.f0uri.linkguard.ui.components.NeonButton
import com.f0uri.linkguard.ui.components.RiskGauge
import com.f0uri.linkguard.ui.components.arabicLabel
import com.f0uri.linkguard.ui.theme.LG
import com.f0uri.linkguard.ui.theme.LinkGuardMono
import com.f0uri.linkguard.ui.theme.Palette
import com.f0uri.linkguard.ui.theme.color
import com.f0uri.linkguard.ui.theme.visual

@Composable
fun ReportScreen(
    report: ScanReport?,
    contentPadding: PaddingValues,
    onRescan: (String) -> Unit,
    onBackToHome: () -> Unit,
) {
    val colors = LG.colors
    if (report == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GlassCard(
                shape = RoundedCornerShape(26.dp),
                padding = PaddingValues(horizontal = 26.dp, vertical = 40.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(colors.softBg)
                            .border(1.dp, colors.softBorder, RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = LgIcons.Report,
                            contentDescription = null,
                            tint = colors.goldText,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Text(
                        text = "لا يوجد تقرير معروض بعد",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.ink,
                    )
                    Text(
                        text = "افحص أي رابط من الصفحة الرئيسية ليظهر هنا التقرير المفصل لطبقات الحماية الست.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSubtle,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(4.dp))
                    NeonButton(
                        text = "فحص رابط جديد",
                        onClick = onBackToHome,
                    )
                }
            }
        }
        return
    }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scroll = rememberScrollState()
    val visual = report.riskLevel.visual()
    val expanded = remember(report.scannedAt) {
        mutableStateMapOf<LayerId, Boolean>().apply {
            report.layers.forEach { layer ->
                put(layer.layer, layer.status == LayerStatus.FAILED || layer.status == LayerStatus.WARNING)
            }
        }
    }
    var confirmOpenAnyway by remember { mutableStateOf(false) }
    var copiedBanner by remember { mutableStateOf(false) }

    val badgeTone = when {
        report.riskLevel == RiskLevel.SAFE -> GitBuildBadgeTone.SAFE
        report.riskLevel.isDangerous -> GitBuildBadgeTone.DANGER
        else -> GitBuildBadgeTone.GOLD
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(contentPadding)
            .padding(horizontal = 18.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        GitBuildSectionHeader(
            title = "تقرير الفحص المفصّل",
            note = "${report.layers.size} طبقات مكتملة",
        )

        // Hero verdict card — GitBuild `.ringwrap` + `.glass`
        GlassCard(
            shape = RoundedCornerShape(26.dp),
            accentBorder = if (report.riskLevel.isDangerous) Palette.DangerBright else Palette.Gold,
            padding = PaddingValues(18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    RiskGauge(
                        score = report.riskScore,
                        level = report.riskLevel,
                        size = 96.dp,
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        GitBuildStatusBadge(
                            label = report.riskLevel.riskLabelText,
                            tone = badgeTone,
                        )
                        Text(
                            text = report.domainInfo.displayDomain.ifBlank { report.url },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = LinkGuardMono,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                textDirection = TextDirection.Ltr,
                            ),
                            color = colors.ink,
                        )
                        Text(
                            text = report.recommendation,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.5.sp,
                                lineHeight = 19.sp,
                            ),
                            color = colors.inkSubtle,
                        )
                    }
                }

                // Inspected URL box in IBM Plex Mono
                GlassSoftCard(
                    shape = RoundedCornerShape(14.dp),
                    padding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = report.url,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = LinkGuardMono,
                                fontSize = 12.sp,
                                textDirection = TextDirection.Ltr,
                            ),
                            color = colors.ink,
                        )

                    }
                }

                // Action buttons
                if (report.riskLevel.isDangerous) {
                    NeonButton(
                        text = "تحذير: فتح الرابط على مسؤوليتك",
                        accent = Palette.DangerBright,
                        onClick = { confirmOpenAnyway = true },
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    NeonButton(
                        text = "فتح الرابط في المتصفح",
                        onClick = { openInBrowser(context, report.url) },
                        leading = {
                            Icon(
                                imageVector = LgIcons.Globe,
                                contentDescription = null,
                                tint = Palette.GoldInk,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GhostButton(
                        text = if (copiedBanner) "تم النسخ" else "نسخ التقرير",
                        goldenTint = copiedBanner,
                        onClick = {
                            clipboard.setText(AnnotatedString(ReportFormatter.copyText(report)))
                            copiedBanner = true
                        },
                        leading = {
                            Icon(
                                imageVector = LgIcons.Copy,
                                contentDescription = null,
                                tint = if (copiedBanner) colors.goldText else colors.inkSubtle,
                                modifier = Modifier.size(15.dp),
                            )
                        },
                        modifier = Modifier.weight(1f),
                    )
                    GhostButton(
                        text = "مشاركة",
                        onClick = { shareReport(context, report) },
                        leading = {
                            Icon(
                                imageVector = LgIcons.Share,
                                contentDescription = null,
                                tint = colors.inkSubtle,
                                modifier = Modifier.size(15.dp),
                            )
                        },
                        modifier = Modifier.weight(1f),
                    )
                    GhostButton(
                        text = "إعادة",
                        onClick = { onRescan(report.url) },
                    )
                }
            }
        }

        // GitBuild `.meta3` metrics
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            ReportMetaTile(
                value = "${report.riskScore}%",
                label = "مؤشر الخطورة",
                valueColor = if (report.riskLevel.isDangerous) Palette.DangerBright else colors.goldText,
                modifier = Modifier.weight(1f),
            )
            ReportMetaTile(
                value = "${report.durationMs}ms",
                label = "زمن التحليل",
                modifier = Modifier.weight(1f),
            )
            ReportMetaTile(
                value = if (report.networkUsed) "متصل" else "محلي",
                label = "وضع الفحص",
                valueColor = colors.goldText,
                isMono = false,
                modifier = Modifier.weight(1f),
            )
        }

        // Top reasons card
        if (report.reasons.isNotEmpty()) {
            GitBuildSectionHeader(
                title = "أبرز أسباب الحكم",
                note = "خلاصة المؤشرات الحاسمة",
            )
            GlassCard(
                shape = RoundedCornerShape(22.dp),
                padding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    report.reasons.forEach { reason ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (report.riskLevel.isDangerous) Palette.DangerBright else colors.goldText),
                            )
                            Text(
                                text = reason,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                                color = colors.ink,
                            )
                        }
                    }
                }
            }
        }

        // 6 Layers expandable glass cards
        GitBuildSectionHeader(
            title = "تفصيل طبقات الفحص الست",
            note = "اضغط على أي طبقة للتفاصيل",
        )
        report.layers.forEach { layer ->
            LayerDetailCard(
                layer = layer,
                isExpanded = expanded[layer.layer] == true,
                onToggle = { expanded[layer.layer] = !(expanded[layer.layer] ?: false) },
            )
        }

        Spacer(Modifier.height(8.dp))
    }

    if (confirmOpenAnyway) {
        AlertDialog(
            onDismissRequest = { confirmOpenAnyway = false },
            containerColor = colors.bg2,
            titleContentColor = colors.ink,
            textContentColor = colors.inkSubtle,
            title = { Text("تأكيد فتح رابط خطير") },
            text = {
                Text(
                    "صُنّف هذا الرابط بمستوى «${report.riskLevel.riskLabelText}» بنتيجة ${report.riskScore}/100. " +
                        "قد يعرّضك فتحه لسرقة كلمات المرور أو البيانات المصرفية. هل تريد المتابعة رغم ذلك؟",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmOpenAnyway = false
                    openInBrowser(context, report.url)
                }) {
                    Text("فتح رغم التحذير", color = Palette.DangerBright)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmOpenAnyway = false }) {
                    Text("إلغاء والبقاء آمنًا", color = colors.goldText)
                }
            },
        )
    }
}

@Composable
private fun ReportMetaTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    valueColor: androidx.compose.ui.graphics.Color? = null,
    isMono: Boolean = true,
) {
    val colors = LG.colors
    GlassSoftCard(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        padding = PaddingValues(vertical = 13.dp, horizontal = 8.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = if (isMono) LinkGuardMono else MaterialTheme.typography.titleMedium.fontFamily,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = valueColor ?: colors.ink,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = colors.inkSubtle,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun LayerDetailCard(
    layer: LayerResult,
    isExpanded: Boolean,
    onToggle: () -> Unit,
) {
    val colors = LG.colors
    val tone = when (layer.status) {
        LayerStatus.PASSED -> GitBuildBadgeTone.GOLD
        LayerStatus.WARNING -> GitBuildBadgeTone.GOLD
        LayerStatus.FAILED -> GitBuildBadgeTone.DANGER
        LayerStatus.SKIPPED -> GitBuildBadgeTone.NEUTRAL
    }

    GlassCard(
        shape = RoundedCornerShape(22.dp),
        accentBorder = if (layer.status == LayerStatus.FAILED) Palette.DangerBright else null,
        padding = PaddingValues(16.dp),
        onClick = onToggle,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GitBuildRowIcon(
                    icon = LgIcons.forLayer(layer.layer),
                    golden = layer.status != LayerStatus.FAILED && layer.status != LayerStatus.SKIPPED,
                    tintOverride = if (layer.status == LayerStatus.FAILED) Palette.DangerBright else null,
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = layer.layer.arabicTitle,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.ink,
                    )
                    Text(
                        text = "${layer.findings.size} ملاحظة · ${layer.durationMs}ms",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = colors.inkSubtle,
                    )
                }
                GitBuildStatusBadge(
                    label = layer.status.arabicLabel(),
                    tone = tone,
                )
            }

            AnimatedVisibility(visible = isExpanded && layer.findings.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(thickness = 1.dp, color = colors.line)
                    layer.findings.forEach { finding ->
                        FindingRow(finding)
                    }
                }
            }
        }
    }
}

@Composable
private fun FindingRow(finding: Finding) {
    val colors = LG.colors
    val dotColor = finding.severity.color()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.softBg)
            .border(1.dp, colors.softBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = finding.title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.ink,
                )
                Text(
                    text = finding.severity.arabicBadge(),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = dotColor,
                )
            }
            Text(
                text = finding.detail,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.5.sp,
                    lineHeight = 19.sp,
                ),
                color = colors.inkSubtle,
            )
        }
    }
}

private fun Severity.arabicBadge(): String = when (this) {
    Severity.INFO -> "معلومة"
    Severity.LOW -> "منخفض"
    Severity.MEDIUM -> "متوسط"
    Severity.HIGH -> "مرتفع"
    Severity.CRITICAL -> "حرج"
}

private fun shareReport(context: android.content.Context, report: ScanReport) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "تقرير LinkGuard — ${report.domainInfo.displayDomain}")
        putExtra(Intent.EXTRA_TEXT, ReportFormatter.copyText(report))
    }
    runCatching {
        context.startActivity(Intent.createChooser(send, "مشاركة التقرير").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

private fun openInBrowser(context: android.content.Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

package com.f0uri.linkguard.ui.home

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.linkguard.data.AppSettings
import com.f0uri.linkguard.engine.model.LayerId
import com.f0uri.linkguard.engine.model.RiskLevel
import com.f0uri.linkguard.engine.model.ScanReport
import com.f0uri.linkguard.ui.ScanUiState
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
import com.f0uri.linkguard.ui.components.LayerProgressList
import com.f0uri.linkguard.ui.components.NeonButton
import com.f0uri.linkguard.ui.components.ScanningRadar
import com.f0uri.linkguard.ui.theme.LG
import com.f0uri.linkguard.ui.theme.LinkGuardMono
import com.f0uri.linkguard.ui.theme.Palette

private data class DemoLink(val label: String, val url: String, val dangerous: Boolean)

private val DEMO_LINKS = listOf(
    DemoLink(
        label = "حملة عروض وهمية (khtiom)",
        url = "http://khtiomlimited.net/YXIvU3hic0dlay80dDhKN2w4azB6NGg3bA",
        dangerous = true,
    ),
    DemoLink(
        label = "انتحال PayPal",
        url = "http://secure-paypal-verify.tk/login?account=suspend",
        dangerous = true,
    ),
    DemoLink(
        label = "موقع آمن (Google)",
        url = "https://www.google.com/search?q=linkguard",
        dangerous = false,
    ),
)

@Composable
fun HomeScreen(
    state: ScanUiState,
    settings: AppSettings,
    history: List<ScanReport>,
    contentPadding: PaddingValues,
    onInputChange: (String) -> Unit,
    onScan: (String) -> Unit,
    onPaste: (String) -> Unit,
    onOpenReport: (ScanReport) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val colors = LG.colors
    val focus = LocalFocusManager.current
    val clipboard = LocalClipboardManager.current
    val scroll = rememberScrollState()

    val totalScans = history.size
    val dangerousCount = history.count { it.riskLevel.isDangerous }
    val safeCount = history.count { it.riskLevel == RiskLevel.SAFE }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(contentPadding)
            .padding(horizontal = 18.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Section 1 — URL input card (matches GitBuild `.sec-title` + `.glass .field` + `.btn-gold`)
        GitBuildSectionHeader(
            title = "فحص رابط جديد",
            note = if (settings.allowOnlineReputation) {
                "محلي + فحص السمعة"
            } else {
                "فحص محلي على الجهاز"
            },
        )

        GlassCard(
            shape = RoundedCornerShape(24.dp),
            padding = PaddingValues(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // `.field` input container in `IBM Plex Mono` LTR
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.softBg)
                            .border(1.dp, colors.softBorder, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = LgIcons.Link,
                            contentDescription = null,
                            tint = colors.goldText,
                            modifier = Modifier.size(19.dp),
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            if (state.input.isEmpty()) {
                                Text(
                                    text = "https://example.com/path",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = LinkGuardMono,
                                        fontSize = 14.sp,
                                        textDirection = TextDirection.Ltr,
                                    ),
                                    color = colors.inkMuted,
                                )
                            }
                            BasicTextField(
                                value = state.input,
                                onValueChange = onInputChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = colors.ink,
                                    fontFamily = LinkGuardMono,
                                    fontSize = 14.5.sp,
                                    textDirection = TextDirection.Ltr,
                                ),
                                cursorBrush = SolidColor(Palette.Gold),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Uri,
                                    imeAction = ImeAction.Search,
                                ),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        focus.clearFocus()
                                        onScan(state.input)
                                    },
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("scan-url"),
                            )
                        }
                        if (state.input.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(colors.softBg)
                                    .border(1.dp, colors.softBorder, RoundedCornerShape(9.dp))
                                    .clickable { onInputChange("") },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = LgIcons.Close,
                                    contentDescription = "مسح",
                                    tint = colors.inkSubtle,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = state.error != null) {
                    Text(
                        text = state.error.orEmpty(),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Palette.DangerBright,
                    )
                }

                NeonButton(
                    text = if (state.isScanning) "جارٍ فحص الرابط…" else "افحص الرابط الآن",
                    enabled = !state.isScanning,
                    onClick = {
                        focus.clearFocus()
                        onScan(state.input)
                    },
                    leading = {
                        Icon(
                            imageVector = LgIcons.Radar,
                            contentDescription = null,
                            tint = Palette.GoldInk,
                            modifier = Modifier.size(19.dp),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GhostButton(
                        text = "لصق وفحص سريع",
                        goldenTint = true,
                        onClick = {
                            val clip = clipboard.getText()?.text.orEmpty()
                            if (clip.isNotBlank()) {
                                focus.clearFocus()
                                onPaste(clip)
                            }
                        },
                        leading = {
                            Icon(
                                imageVector = LgIcons.Clipboard,
                                contentDescription = null,
                                tint = colors.goldText,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        modifier = Modifier.weight(1f),
                    )
                    GhostButton(
                        text = "درع المتصفح",
                        onClick = onOpenSettings,
                        leading = {
                            Icon(
                                imageVector = LgIcons.Shield,
                                contentDescription = null,
                                tint = colors.inkSubtle,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                    )
                }
            }
        }

        // Live scanning card (GitBuild `.ringwrap` + `.steps`)
        AnimatedVisibility(visible = state.isScanning) {
            GlassCard(
                shape = RoundedCornerShape(24.dp),
                accentBorder = Palette.Gold,
                padding = PaddingValues(18.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ScanningRadar(
                        activeLayer = state.activeLayer,
                        completedCount = state.completedLayers.size,
                        totalCount = LayerId.entries.size,
                    )
                    HorizontalDivider(thickness = 1.dp, color = colors.line)
                    LayerProgressList(
                        completed = state.completedLayers,
                        activeLayer = state.activeLayer,
                    )
                }
            }
        }

        // GitBuild `.meta3` 3-tile glass-soft summary row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            MetricTile(
                value = "$totalScans",
                label = "إجمالي الفحوص",
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                value = "$safeCount",
                label = "روابط سليمة",
                valueColor = if (colors.isDark) Palette.Safe else Palette.SafeDeep,
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                value = "$dangerousCount",
                label = "تهديدات مرصودة",
                valueColor = if (dangerousCount > 0) Palette.DangerBright else colors.goldText,
                modifier = Modifier.weight(1f),
            )
        }

        // Section 2 — Quick test links (`.sec-title` + `.glass` rows)
        GitBuildSectionHeader(
            title = "جرّب الفحص العملي",
            note = "أمثلة حقيقية لاختبار الطبقات الست",
        )
        GlassCard(
            shape = RoundedCornerShape(22.dp),
            padding = PaddingValues(vertical = 2.dp),
        ) {
            Column {
                DEMO_LINKS.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                focus.clearFocus()
                                onInputChange(item.url)
                                onScan(item.url)
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        GitBuildRowIcon(
                            icon = if (item.dangerous) LgIcons.Radar else LgIcons.Check,
                            golden = !item.dangerous,
                            tintOverride = if (item.dangerous) Palette.DangerBright else null,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 14f.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = colors.ink,
                            )
                            Text(
                                text = item.url,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = LinkGuardMono,
                                    fontSize = 11.5.sp,
                                    textDirection = TextDirection.Ltr,
                                ),
                                color = colors.inkSubtle,
                            )
                        }
                        GitBuildStatusBadge(
                            label = if (item.dangerous) "اختبار خطر" else "اختبار آمن",
                            tone = if (item.dangerous) GitBuildBadgeTone.DANGER else GitBuildBadgeTone.SAFE,
                        )
                    }
                    if (index < DEMO_LINKS.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = colors.line)
                    }
                }
            }
        }

        // Section 3 — 6-Layer Security Engine overview (`.glass` grouped rows with golden icons & status badges)
        GitBuildSectionHeader(
            title = "طبقات الحماية الست",
            note = "تحليل متسلسل لكل رابط",
        )
        GlassCard(
            shape = RoundedCornerShape(22.dp),
            padding = PaddingValues(vertical = 2.dp),
        ) {
            Column {
                LayerId.entries.forEachIndexed { idx, layer ->
                    val networkDependent = layer == LayerId.REDIRECT_CHECK || layer == LayerId.SSL_CHECK
                    val isReputation = layer == LayerId.REPUTATION_CHECK
                    val active = when {
                        networkDependent -> settings.allowNetwork
                        isReputation -> true
                        else -> true
                    }
                    val badgeLabel = when {
                        isReputation && settings.allowOnlineReputation -> "محلي + سحابي"
                        isReputation -> "محلي"
                        networkDependent && !settings.allowNetwork -> "محلي فقط"
                        else -> "مفعّل"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        GitBuildRowIcon(
                            icon = LgIcons.forLayer(layer),
                            golden = active,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = layer.arabicTitle,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = colors.ink,
                            )
                            Text(
                                text = layer.arabicSubtitle,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                color = colors.inkSubtle,
                            )
                        }
                        GitBuildStatusBadge(
                            label = badgeLabel,
                            tone = if (active) GitBuildBadgeTone.GOLD else GitBuildBadgeTone.NEUTRAL,
                        )
                    }
                    if (idx < LayerId.entries.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = colors.line)
                    }
                }
            }
        }

        // Latest scan card if available
        if (history.isNotEmpty()) {
            val latest = history.first()
            GitBuildSectionHeader(
                title = "آخر فحص محفوظ",
                note = "اضغط لعرض التقرير الكامل",
            )
            LatestScanCard(report = latest, onClick = { onOpenReport(latest) })
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun MetricTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    valueColor: androidx.compose.ui.graphics.Color? = null,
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
                    fontFamily = LinkGuardMono,
                    fontSize = 17.sp,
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
private fun LatestScanCard(
    report: ScanReport,
    onClick: () -> Unit,
) {
    val colors = LG.colors
    val tone = when {
        report.riskLevel == RiskLevel.SAFE -> GitBuildBadgeTone.SAFE
        report.riskLevel.isDangerous -> GitBuildBadgeTone.DANGER
        else -> GitBuildBadgeTone.GOLD
    }
    GlassCard(
        shape = RoundedCornerShape(22.dp),
        padding = PaddingValues(16.dp),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (report.riskLevel.isDangerous) {
                            Brush.linearGradient(listOf(Palette.DangerBright.copy(alpha = 0.22f), Palette.Danger.copy(alpha = 0.12f)))
                        } else {
                            Brush.linearGradient(listOf(Palette.GoldLight.copy(alpha = 0.24f), Palette.Gold.copy(alpha = 0.10f)))
                        },
                    )
                    .border(
                        1.dp,
                        if (report.riskLevel.isDangerous) Palette.Danger.copy(alpha = 0.40f) else Palette.Gold.copy(alpha = 0.36f),
                        RoundedCornerShape(14.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${report.riskScore}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = LinkGuardMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    ),
                    color = if (report.riskLevel.isDangerous) Palette.DangerBright else colors.goldText,
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = report.domainInfo.displayDomain.ifBlank { report.url },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = LinkGuardMono,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        textDirection = TextDirection.Ltr,
                    ),
                    color = colors.ink,
                )
                Text(
                    text = report.reasons.firstOrNull() ?: report.recommendation,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = colors.inkSubtle,
                )
            }
            GitBuildStatusBadge(
                label = report.riskLevel.riskLabelText,
                tone = tone,
            )
        }
    }
}

package com.f0uri.linkguard.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.linkguard.data.ReportFormatter
import com.f0uri.linkguard.engine.model.LayerId
import com.f0uri.linkguard.engine.model.LayerStatus
import com.f0uri.linkguard.engine.model.ScanReport
import com.f0uri.linkguard.ui.ScanUiState
import com.f0uri.linkguard.ui.components.GlassActionButton
import com.f0uri.linkguard.ui.components.GlassCard
import com.f0uri.linkguard.ui.components.GlassPill
import com.f0uri.linkguard.ui.components.HairlineDivider
import com.f0uri.linkguard.ui.components.LgIcons
import com.f0uri.linkguard.ui.components.NeonScanButton
import com.f0uri.linkguard.ui.components.ProtectionGauge
import com.f0uri.linkguard.ui.components.SectionTitle
import com.f0uri.linkguard.ui.theme.CriticalRed
import com.f0uri.linkguard.ui.theme.GoldLight
import com.f0uri.linkguard.ui.theme.GoldPrimary
import com.f0uri.linkguard.ui.theme.LinkGuardSans
import com.f0uri.linkguard.ui.theme.LocalLinkGuardPalette
import com.f0uri.linkguard.ui.theme.SafeGreen
import com.f0uri.linkguard.ui.theme.color

/** The home screen: golden/glass URL scanner, 6-layer live progress, protection gauge, and recent history. */
@Composable
fun HomeScreen(
    state: ScanUiState,
    recent: List<ScanReport>,
    networkAllowed: Boolean,
    onInputChange: (String) -> Unit,
    onScan: () -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit,
    onOpenReport: (ScanReport) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLinkGuardPalette.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp)) {
                Text(
                    text = "فحص الرابط",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.ink,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "أدخل الرابط أو الصقه لبدء الفحص الأمني بست طبقات",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary,
                )
            }
        }

        item {
            UrlInputCard(
                state = state,
                networkAllowed = networkAllowed,
                onInputChange = onInputChange,
                onScan = onScan,
                onPaste = onPaste,
                onClear = onClear,
            )
        }

        item { ScanningPanel(state = state) }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                ProtectionCard(
                    state = state,
                    modifier = Modifier.weight(1f),
                )
                LayersCard(state = state, modifier = Modifier.weight(1f))
            }
        }

        item {
            SectionTitle(
                title = "آخر عمليات الفحص",
                subtitle = "محفوظة محليًا على جهازك فقط",
                trailing = {
                    if (recent.isNotEmpty()) {
                        Text(
                            text = "عرض الكل",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.goldText,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onOpenHistory)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                },
            )
        }

        if (recent.isEmpty()) {
            item { EmptyRecentCard() }
        } else {
            items(recent.take(3), key = { it.id }) { report ->
                RecentScanRow(report = report, onClick = { onOpenReport(report) })
            }
        }

        item {
            Text(
                text = "الفحص الأساسي يعمل على جهازك دون إرسال رابطك إلى أي خادم. الفحص الشبكي (إعادة التوجيه والشهادة) يفتح اتصالًا بالموقع نفسه فقط.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            )
        }
    }
}

@Composable
private fun UrlInputCard(
    state: ScanUiState,
    networkAllowed: Boolean,
    onInputChange: (String) -> Unit,
    onScan: () -> Unit,
    onPaste: () -> Unit,
    onClear: () -> Unit,
) {
    val palette = LocalLinkGuardPalette.current
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        glow = GoldPrimary,
        glowAlpha = 0.16f,
        padding = PaddingValues(18.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(GoldPrimary.copy(alpha = 0.15f))
                        .border(1.dp, GoldPrimary.copy(alpha = 0.34f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = LgIcons.Link,
                        contentDescription = null,
                        tint = palette.goldIcon,
                        modifier = Modifier.size(15.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "أدخل الرابط للفحص",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.ink,
                )
                Spacer(Modifier.weight(1f))
                GlassPill(color = if (networkAllowed) GoldPrimary else palette.inkTertiary) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (networkAllowed) palette.goldText else palette.inkTertiary),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (networkAllowed) "فحص كامل" else "على الجهاز",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (networkAllowed) palette.goldText else palette.inkSecondary,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            UrlField(
                value = state.input,
                enabled = !state.isScanning,
                isError = state.error != null,
                onValueChange = onInputChange,
                onScan = onScan,
                onClear = onClear,
            )

            AnimatedVisibility(visible = state.error != null) {
                Text(
                    text = when (state.error) {
                        "paste_empty" -> "الحافظة فارغة أو لا تحتوي رابطًا صالحًا"
                        "invalid_url" -> "الرجاء إدخال رابط صالح للفحص"
                        else -> state.error.orEmpty()
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = CriticalRed,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassActionButton(
                    text = "لصق من الحافظة",
                    icon = LgIcons.Clipboard,
                    modifier = Modifier.weight(1f),
                    onClick = onPaste,
                )
                GlassActionButton(
                    text = "مسح",
                    icon = LgIcons.Close,
                    accent = palette.inkSecondary,
                    modifier = Modifier.weight(0.52f),
                    enabled = state.input.isNotEmpty() && !state.isScanning,
                    onClick = onClear,
                )
            }

            Spacer(Modifier.height(16.dp))

            NeonScanButton(
                text = if (state.isScanning) "جارٍ الفحص…" else "فحص الآن",
                loading = state.isScanning,
                enabled = state.input.isNotBlank(),
                onClick = onScan,
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = LgIcons.Lock,
                    contentDescription = null,
                    tint = palette.inkTertiary,
                    modifier = Modifier.size(12.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "لن يُرسل الرابط خارج جهازك دون موافقتك",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkTertiary,
                )
            }
        }
    }
}

@Composable
private fun UrlField(
    value: String,
    enabled: Boolean,
    isError: Boolean,
    onValueChange: (String) -> Unit,
    onScan: () -> Unit,
    onClear: () -> Unit,
) {
    val palette = LocalLinkGuardPalette.current
    val shape = RoundedCornerShape(16.dp)
    val borderColor = when {
        isError -> CriticalRed.copy(alpha = 0.72f)
        value.isNotEmpty() -> GoldPrimary.copy(alpha = 0.75f)
        else -> palette.inputBorder
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(shape)
            .background(palette.inputBg)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = LgIcons.Search,
            contentDescription = null,
            tint = if (value.isEmpty()) palette.inkTertiary else palette.goldIcon,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(
                    text = "https://example.com",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = FontFamily.Monospace,
                        textDirection = TextDirection.Ltr,
                    ),
                    color = palette.inkTertiary,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    color = palette.ink,
                    textDirection = TextDirection.Ltr,
                ),
                cursorBrush = SolidColor(GoldPrimary),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Go,
                    autoCorrect = false,
                ),
                keyboardActions = KeyboardActions(onGo = { onScan() }),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (value.isNotEmpty() && enabled) {
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = LgIcons.Close,
                contentDescription = "مسح الحقل",
                tint = palette.goldIcon,
                modifier = Modifier
                    .size(17.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onClear),
            )
        }
    }
}

/** Live six-layer progress while the engine runs. */
@Composable
private fun ScanningPanel(state: ScanUiState) {
    val palette = LocalLinkGuardPalette.current
    AnimatedVisibility(
        visible = state.isScanning || state.completedLayers.isNotEmpty(),
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        GlassCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(16.dp)) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (state.isScanning) "جارٍ تنفيذ الطبقات الست" else "اكتملت الطبقات الست",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.ink,
                    )
                    Spacer(Modifier.weight(1f))
                    if (state.isScanning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(15.dp),
                            color = palette.goldIcon,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        GlassPill(color = GoldPrimary) {
                            Text(
                                text = "${state.completedLayers.size}/6",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.goldText,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                LayerId.entries.forEachIndexed { index, layer ->
                    if (index > 0) Spacer(Modifier.height(4.dp))
                    LayerRow(
                        layer = layer,
                        result = state.completedLayers.firstOrNull { it.layer == layer },
                        isActive = state.activeLayer == layer,
                    )
                }
            }
        }
    }
}

@Composable
private fun LayerRow(
    layer: LayerId,
    result: com.f0uri.linkguard.engine.model.LayerResult?,
    isActive: Boolean,
) {
    val palette = LocalLinkGuardPalette.current
    val statusColor = when {
        result != null -> result.status.color()
        isActive -> GoldLight
        else -> palette.inkTertiary.copy(alpha = 0.65f)
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(statusColor.copy(alpha = 0.13f))
                .border(1.dp, statusColor.copy(alpha = 0.28f), RoundedCornerShape(9.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (isActive) {
                CircularProgressIndicator(
                    modifier = Modifier.size(13.dp),
                    color = GoldLight,
                    strokeWidth = 1.8.dp,
                )
            } else {
                Icon(
                    imageVector = if (result?.status == LayerStatus.PASSED) LgIcons.Check else LgIcons.forLayer(layer),
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = layerTitle(layer),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (result != null || isActive) FontWeight.SemiBold else FontWeight.Normal,
                color = if (result != null || isActive) palette.ink else palette.inkSecondary.copy(alpha = 0.8f),
            )
            if (result != null) {
                Text(
                    text = result.summary,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Text(
            text = when {
                result == null && !isActive -> "—"
                isActive -> "…"
                else -> when (result?.status) {
                    LayerStatus.PASSED -> "سليم"
                    LayerStatus.WARNING -> "تحذير"
                    LayerStatus.FAILED -> "فشل"
                    LayerStatus.SKIPPED -> "متخطّى"
                    null -> "—"
                }
            },
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = statusColor,
        )
    }
}

@Composable
private fun ProtectionCard(state: ScanUiState, modifier: Modifier = Modifier) {
    val palette = LocalLinkGuardPalette.current
    val protection = protectionLevel(state)
    GlassCard(modifier = modifier, padding = PaddingValues(14.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "مستوى الحماية",
                style = MaterialTheme.typography.labelMedium,
                color = palette.inkSecondary,
            )
            Spacer(Modifier.height(10.dp))
            ProtectionGauge(
                protection = protection,
                scanned = state.scannedCount,
                dangerous = state.dangerousCount,
                diameter = 86.dp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = when {
                    state.scannedCount == 0 -> "افحص رابطًا للبدء"
                    protection >= 0.75f -> "حماية جيدة"
                    protection >= 0.45f -> "انتبه للروابط"
                    else -> "خطر مرتفع"
                },
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    state.scannedCount == 0 -> palette.goldText
                    protection >= 0.75f -> SafeGreen
                    protection >= 0.45f -> GoldLight
                    else -> CriticalRed
                },
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun LayersCard(state: ScanUiState, modifier: Modifier = Modifier) {
    val palette = LocalLinkGuardPalette.current
    GlassCard(modifier = modifier, padding = PaddingValues(14.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "محرك الفحص",
                style = MaterialTheme.typography.labelMedium,
                color = palette.inkSecondary,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "6",
                fontFamily = LinkGuardSans,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                color = palette.goldText,
            )
            Text(
                text = "طبقات فحص متتابعة",
                style = MaterialTheme.typography.labelSmall,
                color = palette.ink,
            )
            Spacer(Modifier.height(10.dp))
            HairlineDivider(modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = LgIcons.ShieldCheck,
                    contentDescription = null,
                    tint = palette.goldIcon,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "${state.dangerousCount} خطر محجوب",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkSecondary,
                )
            }
        }
    }
}

@Composable
private fun EmptyRecentCard() {
    val palette = LocalLinkGuardPalette.current
    GlassCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(24.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(GoldPrimary.copy(alpha = 0.13f))
                    .border(1.dp, GoldPrimary.copy(alpha = 0.36f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = LgIcons.Radar,
                    contentDescription = null,
                    tint = palette.goldIcon,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "لا توجد عمليات فحص بعد",
                style = MaterialTheme.typography.titleMedium,
                color = palette.ink,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "ستظهر هنا كل عملية فحص تُجريها مع نتيجتها.",
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun RecentScanRow(report: ScanReport, onClick: () -> Unit) {
    val palette = LocalLinkGuardPalette.current
    GlassCard(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        padding = PaddingValues(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(report.riskLevel.color().copy(alpha = 0.14f))
                    .border(1.dp, report.riskLevel.color().copy(alpha = 0.32f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (report.riskLevel.isDangerous) LgIcons.Warning else LgIcons.ShieldCheck,
                    contentDescription = null,
                    tint = report.riskLevel.color(),
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = report.domainInfo.displayDomain.ifBlank { report.url },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.5.sp,
                        textDirection = TextDirection.Ltr,
                    ),
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = report.riskLabel() + " · " + ReportFormatter.formatDate(report.scannedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.inkSecondary,
                )
            }
            Spacer(Modifier.width(8.dp))
            GlassPill(color = report.riskLevel.color()) {
                Text(
                    text = "${report.riskScore}",
                    style = MaterialTheme.typography.labelSmall,
                    color = report.riskLevel.color(),
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

private fun layerTitle(layer: LayerId): String = when (layer) {
    LayerId.URL_ANALYSIS -> "تحليل الرابط"
    LayerId.DOMAIN_CHECK -> "فحص النطاق"
    LayerId.PHISHING_DETECTION -> "كشف التصيّد"
    LayerId.REDIRECT_CHECK -> "فحص إعادة التوجيه"
    LayerId.SSL_CHECK -> "فحص SSL"
    LayerId.REPUTATION_CHECK -> "فحص السمعة"
}

/** 0..1 protection score derived from history, never from a single scan. */
private fun protectionLevel(state: ScanUiState): Float {
    if (state.scannedCount == 0) return 0.55f
    val dangerousRatio = state.dangerousCount.toFloat() / state.scannedCount
    val base = 1f - dangerousRatio * 0.8f
    return base.coerceIn(0.1f, 1f)
}

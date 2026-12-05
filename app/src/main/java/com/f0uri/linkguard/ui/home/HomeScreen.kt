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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.f0uri.linkguard.ui.components.BrandHeader
import com.f0uri.linkguard.ui.components.GlassActionButton
import com.f0uri.linkguard.ui.components.GlassCard
import com.f0uri.linkguard.ui.components.GlassPill
import com.f0uri.linkguard.ui.components.HairlineDivider
import com.f0uri.linkguard.ui.components.IconPill
import com.f0uri.linkguard.ui.components.LgIcons
import com.f0uri.linkguard.ui.components.NeonScanButton
import com.f0uri.linkguard.ui.components.ProtectionGauge
import com.f0uri.linkguard.ui.components.SectionTitle
import com.f0uri.linkguard.ui.theme.CriticalRed
import com.f0uri.linkguard.ui.theme.EmeraldNeon
import com.f0uri.linkguard.ui.theme.GlassBorder
import com.f0uri.linkguard.ui.theme.IceBlue
import com.f0uri.linkguard.ui.theme.LinkGuardSans
import com.f0uri.linkguard.ui.theme.MediumAmber
import com.f0uri.linkguard.ui.theme.TextPrimary
import com.f0uri.linkguard.ui.theme.TextSecondary
import com.f0uri.linkguard.ui.theme.TextTertiary
import com.f0uri.linkguard.ui.theme.color

/** The home screen: brand, URL input, neon scan action and recent activity. */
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
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            BrandHeader(
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconPill(
                            icon = LgIcons.History,
                            contentDescription = "سجل الفحوصات",
                            onClick = onOpenHistory,
                        )
                        IconPill(
                            icon = LgIcons.Settings,
                            contentDescription = "الإعدادات",
                            onClick = onOpenSettings,
                        )
                    }
                },
            )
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
                subtitle = "محفوظة على جهازك فقط",
                trailing = {
                    if (recent.isNotEmpty()) {
                        Text(
                            text = "عرض الكل",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldNeon,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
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
                text = "الفحص الأساسي يعمل على جهازك دون إرسال رابطك إلى أي خادم. الفحص الشبكي (التحويلات والشهادة) يفتح اتصالًا بالموقع نفسه فقط.",
                style = MaterialTheme.typography.bodySmall,
                color = TextTertiary,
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
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        glow = EmeraldNeon,
        glowAlpha = 0.16f,
        padding = PaddingValues(18.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(EmeraldNeon.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = LgIcons.Link,
                        contentDescription = null,
                        tint = EmeraldNeon,
                        modifier = Modifier.size(15.dp),
                    )
                }
                Spacer(Modifier.width(9.dp))
                Text(
                    text = "أدخل الرابط للفحص",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                )
                Spacer(Modifier.weight(1f))
                GlassPill(color = if (networkAllowed) EmeraldNeon else TextTertiary) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (networkAllowed) EmeraldNeon else TextTertiary),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (networkAllowed) "فحص كامل" else "على الجهاز",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (networkAllowed) EmeraldNeon else TextSecondary,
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
                    accent = TextSecondary,
                    modifier = Modifier.weight(0.55f),
                    enabled = state.input.isNotEmpty() && !state.isScanning,
                    onClick = onClear,
                )
            }

            Spacer(Modifier.height(18.dp))

            NeonScanButton(
                text = if (state.isScanning) "SCANNING" else "SCAN NOW",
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
                    tint = TextTertiary,
                    modifier = Modifier.size(11.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "لن يُرسل الرابط خارج جهازك دون موافقتك",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary,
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
    val shape = RoundedCornerShape(14.dp)
    val borderColor = when {
        isError -> CriticalRed.copy(alpha = 0.7f)
        value.isNotEmpty() -> EmeraldNeon.copy(alpha = 0.45f)
        else -> GlassBorder
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.35f))
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = LgIcons.Search,
            contentDescription = null,
            tint = if (value.isEmpty()) TextTertiary else EmeraldNeon,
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
                    color = TextTertiary,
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
                    color = TextPrimary,
                    textDirection = TextDirection.Ltr,
                ),
                cursorBrush = SolidColor(EmeraldNeon),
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
                tint = TextSecondary,
                modifier = Modifier
                    .size(16.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onClear),
            )
        }
    }
}

/** Live six-layer progress while the engine runs. */
@Composable
private fun ScanningPanel(state: ScanUiState) {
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
                        color = TextPrimary,
                    )
                    Spacer(Modifier.weight(1f))
                    if (state.isScanning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = EmeraldNeon,
                            strokeWidth = 1.8.dp,
                        )
                    } else {
                        Text(
                            text = "${state.completedLayers.size}/6",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldNeon,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                LayerId.entries.forEachIndexed { index, layer ->
                    if (index > 0) Spacer(Modifier.height(3.dp))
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
    val statusColor = when {
        result != null -> result.status.color()
        isActive -> IceBlue
        else -> TextTertiary.copy(alpha = 0.5f)
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(statusColor.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            if (isActive) {
                CircularProgressIndicator(
                    modifier = Modifier.size(13.dp),
                    color = IceBlue,
                    strokeWidth = 1.6.dp,
                )
            } else {
                Icon(
                    imageVector = if (result?.status == LayerStatus.PASSED) LgIcons.Check else LgIcons.forLayer(layer),
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(13.dp),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = layerTitle(layer),
                style = MaterialTheme.typography.bodyMedium,
                color = if (result != null || isActive) TextPrimary else TextSecondary.copy(alpha = 0.75f),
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
            color = statusColor,
        )
    }
}

@Composable
private fun ProtectionCard(state: ScanUiState, modifier: Modifier = Modifier) {
    val protection = protectionLevel(state)
    GlassCard(modifier = modifier, padding = PaddingValues(14.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "مستوى الحماية",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
            )
            Spacer(Modifier.height(10.dp))
            ProtectionGauge(
                protection = protection,
                scanned = state.scannedCount,
                dangerous = state.dangerousCount,
                diameter = 84.dp,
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
                    protection >= 0.75f -> EmeraldNeon
                    protection >= 0.45f -> MediumAmber
                    else -> CriticalRed
                },
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun LayersCard(state: ScanUiState, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier, padding = PaddingValues(14.dp)) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "المحرك الذكي",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "6",
                fontFamily = LinkGuardSans,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                color = EmeraldNeon,
            )
            Text(
                text = "طبقات فحص متتابعة",
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
            )
            Spacer(Modifier.height(8.dp))
            HairlineDivider()
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = LgIcons.Bolt,
                    contentDescription = null,
                    tint = EmeraldNeon,
                    modifier = Modifier.size(11.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "${state.dangerousCount} خطر محجوب",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun EmptyRecentCard() {
    GlassCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(20.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.04f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = LgIcons.Radar,
                    contentDescription = null,
                    tint = TextTertiary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "لا توجد عمليات فحص بعد",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
            )
            Text(
                text = "ستظهر هنا كل عملية فحص تُجريها مع نتيجتها.",
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun RecentScanRow(report: ScanReport, onClick: () -> Unit) {
    GlassCard(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        padding = PaddingValues(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(report.riskLevel.color().copy(alpha = 0.12f))
                    .border(1.dp, report.riskLevel.color().copy(alpha = 0.25f), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (report.riskLevel.isDangerous) LgIcons.Warning else LgIcons.ShieldCheck,
                    contentDescription = null,
                    tint = report.riskLevel.color(),
                    modifier = Modifier.size(17.dp),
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
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = report.riskLabel() + " · " + ReportFormatter.formatDate(report.scannedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
            }
            Spacer(Modifier.width(8.dp))
            GlassPill(color = report.riskLevel.color()) {
                Text(
                    text = "${report.riskScore}",
                    style = MaterialTheme.typography.labelSmall,
                    color = report.riskLevel.color(),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

private fun layerTitle(layer: LayerId): String = when (layer) {
    LayerId.URL_ANALYSIS -> "تحليل بنية الرابط"
    LayerId.DOMAIN_CHECK -> "فحص النطاق"
    LayerId.PHISHING_DETECTION -> "كشف التصيّد"
    LayerId.REDIRECT_CHECK -> "تتبع التحويلات"
    LayerId.SSL_CHECK -> "شهادة SSL"
    LayerId.REPUTATION_CHECK -> "السمعة والمؤشرات"
}

/** 0..1 protection score derived from history, never from a single scan. */
private fun protectionLevel(state: ScanUiState): Float {
    if (state.scannedCount == 0) return 0.55f
    val dangerousRatio = state.dangerousCount.toFloat() / state.scannedCount
    val base = 1f - dangerousRatio * 0.8f
    return base.coerceIn(0.1f, 1f)
}

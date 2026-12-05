package com.f0uri.linkguard.ui.history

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.linkguard.data.ReportFormatter
import com.f0uri.linkguard.engine.model.RiskLevel
import com.f0uri.linkguard.engine.model.ScanReport
import com.f0uri.linkguard.ui.components.GlassActionButton
import com.f0uri.linkguard.ui.components.GlassCard
import com.f0uri.linkguard.ui.components.GlassPill
import com.f0uri.linkguard.ui.components.HairlineDivider
import com.f0uri.linkguard.ui.components.IconPill
import com.f0uri.linkguard.ui.components.LgIcons
import com.f0uri.linkguard.ui.components.ScreenHeader
import com.f0uri.linkguard.ui.theme.CriticalRed
import com.f0uri.linkguard.ui.theme.GoldActionBrush
import com.f0uri.linkguard.ui.theme.GoldInk
import com.f0uri.linkguard.ui.theme.GoldLight
import com.f0uri.linkguard.ui.theme.GoldPrimary
import com.f0uri.linkguard.ui.theme.LinkGuardSans
import com.f0uri.linkguard.ui.theme.LocalLinkGuardPalette
import com.f0uri.linkguard.ui.theme.color

private enum class HistoryFilter(val label: String) {
    ALL("الكل"),
    SAFE("الآمنة"),
    SUSPICIOUS("المشبوهة"),
}

/** Locally stored scan history with QRMaster-style golden filter pills, search, delete, and clear. */
@Composable
fun HistoryScreen(
    scans: List<ScanReport>,
    onBack: () -> Unit,
    onOpen: (ScanReport) -> Unit,
    onDelete: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLinkGuardPalette.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(HistoryFilter.ALL) }
    var confirmClear by remember { mutableStateOf(false) }

    val filtered = remember(scans, query, filter) {
        scans.filter { report ->
            val matchesFilter = when (filter) {
                HistoryFilter.ALL -> true
                HistoryFilter.SAFE -> report.riskLevel == RiskLevel.SAFE || report.riskLevel == RiskLevel.LOW
                HistoryFilter.SUSPICIOUS -> report.riskLevel != RiskLevel.SAFE && report.riskLevel != RiskLevel.LOW
            }
            val matchesQuery = query.isBlank() ||
                report.url.contains(query, ignoreCase = true) ||
                report.domainInfo.host.contains(query, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenHeader(
                title = "سجل الفحوصات",
                subtitle = "محفوظ محليًا على جهازك فقط · ${scans.size} عملية",
                trailing = {
                    if (scans.isNotEmpty()) {
                        IconPill(
                            icon = LgIcons.Trash,
                            contentDescription = "حذف السجل",
                            tint = CriticalRed.copy(alpha = 0.92f),
                            onClick = { confirmClear = true },
                        )
                    }
                },
            )
        }

        // QRMaster-style golden pill segmented filter
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.inputBg)
                    .border(1.dp, palette.inputBorder, RoundedCornerShape(999.dp))
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                HistoryFilter.entries.forEach { option ->
                    val selected = filter == option
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (selected) GoldActionBrush
                                else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent)),
                            )
                            .clickable { filter = option },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = option.label,
                            fontFamily = LinkGuardSans,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = if (selected) GoldInk else palette.inkSecondary,
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.inputBg)
                    .border(1.dp, palette.inputBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = LgIcons.Search,
                    contentDescription = null,
                    tint = palette.goldIcon,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(9.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "ابحث في السجل…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.inkTertiary,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = LinkGuardSans,
                            color = palette.ink,
                            fontSize = 14.sp,
                        ),
                        cursorBrush = SolidColor(GoldPrimary),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (query.isNotEmpty()) {
                    Icon(
                        imageVector = LgIcons.Close,
                        contentDescription = "مسح البحث",
                        tint = palette.goldIcon,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { query = "" },
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(30.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(GoldPrimary.copy(alpha = 0.13f))
                                .border(1.dp, GoldPrimary.copy(alpha = 0.36f), RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = LgIcons.History,
                                contentDescription = null,
                                tint = palette.goldIcon,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (scans.isEmpty()) "السجل فارغ" else "لا توجد نتائج مطابقة",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.ink,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = if (scans.isEmpty()) "ستظهر هنا كل عمليات الفحص التي تُجريها مع نتيجتها." else "جرّب كلمة بحث أخرى أو غيّر التصفية.",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.inkSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { report ->
                HistoryRow(
                    report = report,
                    onClick = { onOpen(report) },
                    onDelete = { onDelete(report.id) },
                )
            }
        }

        if (scans.isNotEmpty()) {
            item {
                GlassActionButton(
                    text = "حذف كامل السجل",
                    icon = LgIcons.Trash,
                    accent = CriticalRed,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { confirmClear = true },
                )
            }
        }
    }

    if (confirmClear) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { confirmClear = false }) {
            GlassCard(padding = PaddingValues(22.dp), glow = CriticalRed, glowAlpha = 0.22f) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "حذف كامل السجل؟",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.ink,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "سيُحذف سجل الفحوصات نهائيًا من هذا الجهاز ولا يمكن استرجاعه.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassActionButton(
                            text = "إلغاء",
                            accent = GoldLight,
                            modifier = Modifier.weight(1f),
                            onClick = { confirmClear = false },
                        )
                        GlassActionButton(
                            text = "حذف",
                            accent = CriticalRed,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                confirmClear = false
                                onClearAll()
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(report: ScanReport, onClick: () -> Unit, onDelete: () -> Unit) {
    val palette = LocalLinkGuardPalette.current
    val accent = report.riskLevel.color()
    GlassCard(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        padding = PaddingValues(14.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(accent.copy(alpha = 0.14f))
                        .border(1.dp, accent.copy(alpha = 0.32f), RoundedCornerShape(13.dp)),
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
                        modifier = Modifier.size(17.dp),
                    )
                }
                Spacer(Modifier.width(11.dp))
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
                        text = ReportFormatter.formatDate(report.scannedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkSecondary,
                    )
                }
                GlassPill(color = accent) {
                    Text(
                        text = report.riskLabel(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(palette.inputBg)
                        .border(1.dp, palette.line, RoundedCornerShape(9.dp))
                        .clickable(onClick = onDelete),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = LgIcons.Close,
                        contentDescription = "حذف",
                        tint = palette.goldIcon,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
            Spacer(Modifier.height(9.dp))
            HairlineDivider(modifier = Modifier.fillMaxWidth(), alpha = 0.10f)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = report.url,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        textDirection = TextDirection.Ltr,
                    ),
                    color = palette.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${report.riskScore}/100",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                )
            }
        }
    }
}

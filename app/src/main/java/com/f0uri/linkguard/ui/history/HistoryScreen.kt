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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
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
import com.f0uri.linkguard.ui.theme.EmeraldNeon
import com.f0uri.linkguard.ui.theme.GlassBorder
import com.f0uri.linkguard.ui.theme.TextPrimary
import com.f0uri.linkguard.ui.theme.TextSecondary
import com.f0uri.linkguard.ui.theme.TextTertiary
import com.f0uri.linkguard.ui.theme.color

/** Locally stored scan history with search, delete and clear. */
@Composable
fun HistoryScreen(
    scans: List<ScanReport>,
    onBack: () -> Unit,
    onOpen: (ScanReport) -> Unit,
    onDelete: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    var confirmClear by remember { mutableStateOf(false) }

    val filtered = remember(scans, query) {
        if (query.isBlank()) scans
        else scans.filter { it.url.contains(query, true) || it.domainInfo.host.contains(query, true) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenHeader(
                title = "سجل الفحوصات",
                subtitle = "محفوظ محليًا على جهازك فقط · ${scans.size} عملية",
                onBack = onBack,
                trailing = {
                    if (scans.isNotEmpty()) {
                        IconPill(
                            icon = LgIcons.Trash,
                            contentDescription = "حذف السجل",
                            tint = CriticalRed.copy(alpha = 0.9f),
                            onClick = { confirmClear = true },
                        )
                    }
                },
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Color.Black.copy(alpha = 0.32f))
                    .border(1.dp, GlassBorder, RoundedCornerShape(13.dp))
                    .padding(horizontal = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = LgIcons.Search,
                    contentDescription = null,
                    tint = TextTertiary,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(9.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "ابحث في السجل",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextTertiary,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = TextPrimary, fontSize = 14.sp),
                        cursorBrush = SolidColor(EmeraldNeon),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (query.isNotEmpty()) {
                    Icon(
                        imageVector = LgIcons.Close,
                        contentDescription = "مسح البحث",
                        tint = TextSecondary,
                        modifier = Modifier
                            .size(15.dp)
                            .clickable { query = "" },
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(26.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = LgIcons.History,
                            contentDescription = null,
                            tint = TextTertiary,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (scans.isEmpty()) "السجل فارغ" else "لا نتائج مطابقة",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        Text(
                            text = if (scans.isEmpty()) "ستظهر هنا كل عمليات الفحص التي تُجريها مع نتيجتها." else "جرّب كلمة بحث أخرى.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextTertiary,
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
                        color = TextPrimary,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "سيُحذف سجل الفحوصات نهائيًا من هذا الجهاز ولا يمكن استرجاعه.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassActionButton(
                            text = "إلغاء",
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
    val accent = report.riskLevel.color()
    GlassCard(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        padding = PaddingValues(14.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.12f)),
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
                        modifier = Modifier.size(16.dp),
                    )
                }
                Spacer(Modifier.width(11.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = report.domainInfo.displayDomain.ifBlank { report.url },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                            textDirection = TextDirection.Ltr,
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = ReportFormatter.formatDate(report.scannedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary,
                    )
                }
                GlassPill(color = accent) {
                    Text(
                        text = report.riskLabel(),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                    )
                }
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = LgIcons.Close,
                    contentDescription = "حذف",
                    tint = TextTertiary,
                    modifier = Modifier
                        .size(14.dp)
                        .clickable(onClick = onDelete),
                )
            }
            Spacer(Modifier.height(9.dp))
            HairlineDivider(alpha = 0.06f)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = report.url,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        textDirection = TextDirection.Ltr,
                    ),
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${report.riskScore}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                )
            }
        }
    }
}

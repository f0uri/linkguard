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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.linkguard.engine.model.RiskLevel
import com.f0uri.linkguard.engine.model.ScanReport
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
import com.f0uri.linkguard.ui.theme.LG
import com.f0uri.linkguard.ui.theme.LinkGuardMono
import com.f0uri.linkguard.ui.theme.Palette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class Filter { ALL, SAFE, SUSPICIOUS, DANGEROUS }

@Composable
fun HistoryScreen(
    items: List<ScanReport>,
    contentPadding: PaddingValues,
    onOpen: (ScanReport) -> Unit,
    onRemove: (ScanReport) -> Unit,
    onClearAll: () -> Unit,
    onStartScan: () -> Unit,
) {
    val colors = LG.colors
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(Filter.ALL) }
    var confirmClear by remember { mutableStateOf(false) }

    val filtered = remember(items, query, filter) {
        items.filter { report ->
            val q = query.trim()
            val matchesQuery = q.isEmpty() ||
                report.domainInfo.displayDomain.contains(q, ignoreCase = true) ||
                report.url.contains(q, ignoreCase = true) ||
                report.reasons.any { it.contains(q, ignoreCase = true) }
            val matchesFilter = when (filter) {
                Filter.ALL -> true
                Filter.SAFE -> report.riskLevel == RiskLevel.SAFE
                Filter.SUSPICIOUS -> report.riskLevel == RiskLevel.LOW || report.riskLevel == RiskLevel.MEDIUM
                Filter.DANGEROUS -> report.riskLevel.isDangerous
            }
            matchesQuery && matchesFilter
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 4.dp,
            bottom = contentPadding.calculateBottomPadding() + 12.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GitBuildSectionHeader(
                    title = "سجل الروابط المفحوصة",
                    note = "${items.size} فحص محفوظ",
                    modifier = Modifier.weight(1f),
                )
                if (items.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.softBg)
                            .border(1.dp, colors.softBorder, RoundedCornerShape(12.dp))
                            .clickable { confirmClear = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = LgIcons.Trash,
                            contentDescription = "حذف السجل",
                            tint = Palette.DangerBright,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }
            }
        }

        // GitBuild `.sign-note` privacy banner
        item {
            GlassSoftCard(
                shape = RoundedCornerShape(18.dp),
                padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp),
                ) {
                    GitBuildRowIcon(icon = LgIcons.Lock, golden = true)
                    Text(
                        text = "يُحفظ سجل الفحوصات محليًا على هاتفك فقط — لا يغادر جهازك أبدًا ويمكن مسحه في أي وقت.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.5.sp,
                            lineHeight = 19.sp,
                        ),
                        color = colors.inkSubtle,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        if (items.isNotEmpty()) {
            // Search box + segmented filter chips
            item {
                GlassCard(
                    shape = RoundedCornerShape(22.dp),
                    padding = PaddingValues(14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.softBg)
                                .border(1.dp, colors.softBorder, RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                        ) {
                            Icon(
                                imageVector = LgIcons.Search,
                                contentDescription = null,
                                tint = colors.goldText,
                                modifier = Modifier.size(17.dp),
                            )
                            Box(modifier = Modifier.weight(1f)) {
                                if (query.isEmpty()) {
                                    Text(
                                        text = "ابحث بالنطاق أو الرابط أو سبب الحكم…",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                        color = colors.inkMuted,
                                    )
                                }
                                BasicTextField(
                                    value = query,
                                    onValueChange = { query = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = colors.ink,
                                        fontSize = 13.5.sp,
                                    ),
                                    cursorBrush = SolidColor(Palette.Gold),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            if (query.isNotEmpty()) {
                                Icon(
                                    imageVector = LgIcons.Close,
                                    contentDescription = "مسح",
                                    tint = colors.inkMuted,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { query = "" },
                                )
                            }
                        }

                        // GitBuild `.segmented` style filter row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(15.dp))
                                .background(colors.softBg)
                                .border(1.dp, colors.softBorder, RoundedCornerShape(15.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            FilterTab("الكل", filter == Filter.ALL, Modifier.weight(1f)) { filter = Filter.ALL }
                            FilterTab("آمن", filter == Filter.SAFE, Modifier.weight(1f)) { filter = Filter.SAFE }
                            FilterTab("مشبوه", filter == Filter.SUSPICIOUS, Modifier.weight(1f)) { filter = Filter.SUSPICIOUS }
                            FilterTab("خطير", filter == Filter.DANGEROUS, Modifier.weight(1f)) { filter = Filter.DANGEROUS }
                        }
                    }
                }
            }
        }

        if (items.isEmpty()) {
            item {
                GlassCard(
                    shape = RoundedCornerShape(26.dp),
                    padding = PaddingValues(horizontal = 26.dp, vertical = 42.dp),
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
                                imageVector = LgIcons.History,
                                contentDescription = null,
                                tint = colors.goldText,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                        Text(
                            text = "لا توجد فحوصات محفوظة بعد",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.ink,
                        )
                        Text(
                            text = "ستظهر هنا جميع الروابط التي تفحصها مع درجة خطورتها وتاريخ الفحص.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkSubtle,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(4.dp))
                        NeonButton(
                            text = "ابدأ أول فحص",
                            onClick = onStartScan,
                        )
                    }
                }
            }
        } else if (filtered.isEmpty()) {
            item {
                GlassCard(
                    shape = RoundedCornerShape(22.dp),
                    padding = PaddingValues(24.dp),
                ) {
                    Text(
                        text = "لا توجد نتائج تطابق البحث أو التصفية الحالية.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSubtle,
                    )
                }
            }
        } else {
            items(filtered, key = { "${it.url}#${it.scannedAt}" }) { report ->
                HistoryProjectRow(
                    report = report,
                    onClick = { onOpen(report) },
                    onDelete = { onRemove(report) },
                )
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            containerColor = colors.bg2,
            titleContentColor = colors.ink,
            textContentColor = colors.inkSubtle,
            title = { Text("مسح السجل بالكامل") },
            text = { Text("سيتم حذف جميع الفحوصات المحفوظة (${items.size}) نهائيًا من هذا الجهاز.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    onClearAll()
                }) {
                    Text("مسح الكل", color = Palette.DangerBright)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text("إلغاء", color = colors.goldText)
                }
            },
        )
    }
}

@Composable
private fun FilterTab(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = LG.colors
    val shape = RoundedCornerShape(11.dp)
    val mod = if (selected) {
        Modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(Palette.GoldLight, Palette.Gold)))
    } else {
        Modifier.clip(shape)
    }
    Box(
        modifier = modifier
            .then(mod)
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (selected) Palette.GoldInk else colors.inkSubtle,
        )
    }
}

/**
 * Exact GitBuild `.proj` row (`46x46dp` rounded-14dp tile + `IBM Plex Mono` domain + status pill + delete icon).
 */
@Composable
private fun HistoryProjectRow(
    report: ScanReport,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = LG.colors
    val formatter = remember { SimpleDateFormat("yyyy/MM/dd · HH:mm", Locale.US) }
    val tone = when {
        report.riskLevel == RiskLevel.SAFE -> GitBuildBadgeTone.SAFE
        report.riskLevel.isDangerous -> GitBuildBadgeTone.DANGER
        else -> GitBuildBadgeTone.GOLD
    }

    GlassCard(
        shape = RoundedCornerShape(22.dp),
        padding = PaddingValues(horizontal = 15.dp, vertical = 14.dp),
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
                            Brush.linearGradient(listOf(Palette.DangerBright.copy(alpha = 0.22f), Palette.Danger.copy(alpha = 0.10f)))
                        } else {
                            Brush.linearGradient(listOf(Palette.GoldLight.copy(alpha = 0.24f), Palette.Gold.copy(alpha = 0.10f)))
                        },
                    )
                    .border(
                        1.dp,
                        if (report.riskLevel.isDangerous) Palette.Danger.copy(alpha = 0.42f) else Palette.Gold.copy(alpha = 0.36f),
                        RoundedCornerShape(14.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${report.riskScore}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = LinkGuardMono,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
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
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        textDirection = TextDirection.Ltr,
                    ),
                    color = colors.ink,
                )
                Text(
                    text = report.reasons.firstOrNull() ?: report.recommendation,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = colors.inkSubtle,
                )
                Text(
                    text = formatter.format(Date(report.scannedAt)),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = LinkGuardMono,
                        fontSize = 11.sp,
                        textDirection = TextDirection.Ltr,
                    ),
                    color = colors.inkMuted,
                )
            }

            GitBuildStatusBadge(
                label = report.riskLevel.riskLabelText,
                tone = tone,
            )

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.softBg)
                    .border(1.dp, colors.softBorder, RoundedCornerShape(10.dp))
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = LgIcons.Close,
                    contentDescription = "حذف",
                    tint = colors.inkMuted,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

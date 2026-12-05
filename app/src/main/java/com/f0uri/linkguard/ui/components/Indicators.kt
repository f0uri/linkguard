package com.f0uri.linkguard.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.linkguard.engine.model.LayerId
import com.f0uri.linkguard.engine.model.LayerResult
import com.f0uri.linkguard.engine.model.LayerStatus
import com.f0uri.linkguard.engine.model.RiskLevel
import com.f0uri.linkguard.ui.theme.LG
import com.f0uri.linkguard.ui.theme.LinkGuardMono
import com.f0uri.linkguard.ui.theme.Palette
import com.f0uri.linkguard.ui.theme.color
import com.f0uri.linkguard.ui.theme.visual

/**
 * GitBuild `.ring` gauge (`96dp`–`156dp` circular ring with `IBM Plex Mono` score/percentage).
 */
@Composable
fun RiskGauge(
    score: Int,
    level: RiskLevel,
    modifier: Modifier = Modifier,
    size: Dp = 104.dp,
) {
    val visual = level.visual()
    val colors = LG.colors
    val animated = remember { Animatable(0f) }
    LaunchedEffect(score) {
        animated.animateTo(
            targetValue = score.coerceIn(0, 100) / 100f,
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        )
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 8.dp.toPx()
            val inset = stroke / 2 + 2.dp.toPx()
            val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)

            drawArc(
                color = colors.track,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            val sweep = 360f * animated.value.coerceAtLeast(if (level == RiskLevel.SAFE) 1f else 0.04f)
            val arcColor = if (level == RiskLevel.SAFE) Palette.GoldLight else visual.fg
            drawArc(
                brush = if (level == RiskLevel.SAFE || level == RiskLevel.LOW) {
                    Brush.sweepGradient(listOf(Palette.GoldLight, Palette.Gold, Palette.GoldLight))
                } else {
                    Brush.sweepGradient(listOf(arcColor, arcColor.copy(alpha = 0.8f), arcColor))
                },
                startAngle = -90f,
                sweepAngle = if (level == RiskLevel.SAFE) 360f else sweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${score.coerceIn(0, 100)}",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = LinkGuardMono,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = if (level == RiskLevel.SAFE || level == RiskLevel.LOW) colors.goldText else visual.fg,
            )
            Text(
                text = "/100",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = LinkGuardMono,
                    fontSize = 10.5.sp,
                ),
                color = colors.inkMuted,
            )
        }
    }
}

/**
 * Animated golden radar ring shown while the 6 layers execute (`IBM Plex` + GitBuild gold).
 */
@Composable
fun ScanningRadar(
    activeLayer: LayerId?,
    completedCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier,
) {
    val colors = LG.colors
    val infinite = rememberInfiniteTransition(label = "radar")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Restart),
        label = "angle",
    )
    val pct = ((completedCount.toFloat() / totalCount.coerceAtLeast(1)) * 100).toInt().coerceIn(0, 100)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(modifier = Modifier.size(92.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 7.dp.toPx()
                val inset = stroke / 2 + 2.dp.toPx()
                val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                drawArc(
                    color = colors.track,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke),
                )
                rotate(angle) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(
                                Color.Transparent,
                                Palette.Gold.copy(alpha = 0.45f),
                                Palette.GoldLight,
                            ),
                        ),
                        startAngle = 0f,
                        sweepAngle = 240f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                }
            }
            Text(
                text = "$pct%",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = LinkGuardMono,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = colors.goldText,
            )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = activeLayer?.arabicTitle ?: "تجهيز الفحص…",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = colors.ink,
            )
            Text(
                text = activeLayer?.arabicSubtitle ?: "يمر الرابط عبر 6 طبقات فحص أمنية متتابعة",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                color = colors.inkSubtle,
            )
            Text(
                text = "$completedCount / $totalCount layers",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = LinkGuardMono,
                    fontSize = 12.sp,
                ),
                color = colors.goldText,
            )
        }
    }
}

/**
 * GitBuild `.step` row showing each of the 6 layers with a circular status badge + progress bar.
 */
@Composable
fun LayerProgressList(
    completed: List<LayerResult>,
    activeLayer: LayerId?,
    modifier: Modifier = Modifier,
) {
    val colors = LG.colors
    val byId = remember(completed) { completed.associateBy { it.layer } }

    Column(modifier = modifier.fillMaxWidth()) {
        LayerId.entries.forEachIndexed { idx, id ->
            val done = byId[id]
            val isActive = activeLayer == id && done == null

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Circular `.sic2` step icon (32dp)
                val circleModifier = when {
                    done != null && done.status == LayerStatus.FAILED -> Modifier
                        .background(Palette.Danger.copy(alpha = 0.14f), CircleShape)
                        .border(1.dp, Palette.Danger.copy(alpha = 0.50f), CircleShape)
                    done != null && done.status == LayerStatus.WARNING -> Modifier
                        .background(Palette.Warn.copy(alpha = 0.14f), CircleShape)
                        .border(1.dp, Palette.Warn.copy(alpha = 0.45f), CircleShape)
                    done != null -> Modifier
                        .background(
                            Brush.linearGradient(listOf(Palette.GoldLight, Palette.Gold)),
                            CircleShape,
                        )
                    isActive -> Modifier
                        .background(Palette.Gold.copy(alpha = 0.14f), CircleShape)
                        .border(1.dp, Palette.Gold.copy(alpha = 0.60f), CircleShape)
                    else -> Modifier
                        .background(colors.softBg, CircleShape)
                        .border(1.dp, colors.softBorder, CircleShape)
                }

                val iconTint = when {
                    done != null && done.status == LayerStatus.FAILED -> Palette.DangerBright
                    done != null && done.status == LayerStatus.WARNING -> Palette.Warn
                    done != null -> Palette.GoldInk
                    isActive -> colors.goldText
                    else -> colors.inkMuted
                }

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .then(circleModifier),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (done != null && done.status == LayerStatus.PASSED) LgIcons.Check else LgIcons.forLayer(id),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(15.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = id.arabicTitle,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = if (done?.status == LayerStatus.FAILED) Palette.DangerBright else colors.ink,
                    )
                    Text(
                        text = when {
                            done != null -> done.status.arabicLabel()
                            isActive -> "جارٍ الفحص الآن…"
                            else -> "في قائمة الانتظار…"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = colors.inkSubtle,
                    )
                    if (isActive) {
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(colors.track),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.65f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(Brush.horizontalGradient(listOf(Palette.GoldLight, Palette.Gold))),
                            )
                        }
                    }
                }

                if (done != null) {
                    val tone = when (done.status) {
                        LayerStatus.PASSED -> GitBuildBadgeTone.GOLD
                        LayerStatus.WARNING -> GitBuildBadgeTone.GOLD
                        LayerStatus.FAILED -> GitBuildBadgeTone.DANGER
                        LayerStatus.SKIPPED -> GitBuildBadgeTone.NEUTRAL
                    }
                    GitBuildStatusBadge(
                        label = "${done.durationMs}ms",
                        tone = tone,
                    )
                } else {
                    Text(
                        text = "0${idx + 1}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = LinkGuardMono,
                            fontSize = 11.5.sp,
                        ),
                        color = colors.inkMuted,
                    )
                }
            }
        }
    }
}

fun LayerStatus.arabicLabel(): String = when (this) {
    LayerStatus.PASSED -> "سليم"
    LayerStatus.WARNING -> "ملاحظات"
    LayerStatus.FAILED -> "خطر"
    LayerStatus.SKIPPED -> "مُتخطّى"
}

val LayerId.arabicTitle: String get() = com.f0uri.linkguard.data.ReportFormatter.layerName(this)
val LayerId.arabicSubtitle: String get() = when (this) {
    LayerId.URL_ANALYSIS -> "بنية الرابط ومؤشراته"
    LayerId.DOMAIN_CHECK -> "تحليل النطاق والهوية"
    LayerId.PHISHING_DETECTION -> "علامات التصيّد"
    LayerId.REDIRECT_CHECK -> "مسار التحويلات"
    LayerId.SSL_CHECK -> "شهادة الاتصال"
    LayerId.REPUTATION_CHECK -> "مؤشرات السمعة"
}
val RiskLevel.riskLabelText: String get() = when (this) {
    RiskLevel.SAFE -> "آمن"
    RiskLevel.LOW -> "خطورة منخفضة"
    RiskLevel.MEDIUM -> "خطورة متوسطة"
    RiskLevel.HIGH -> "خطير"
    RiskLevel.CRITICAL -> "خطير جدًا"
}
val RiskLevel.riskSummaryText: String get() = riskLabelText

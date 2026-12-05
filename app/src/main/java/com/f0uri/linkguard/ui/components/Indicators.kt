package com.f0uri.linkguard.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.linkguard.ui.theme.CriticalRed
import com.f0uri.linkguard.ui.theme.GoldDeep
import com.f0uri.linkguard.ui.theme.GoldLight
import com.f0uri.linkguard.ui.theme.GoldPrimary
import com.f0uri.linkguard.ui.theme.LinkGuardSans
import com.f0uri.linkguard.ui.theme.LocalLinkGuardPalette
import com.f0uri.linkguard.ui.theme.SafeGreen

/**
 * Protection gauge: a golden/semantic 270° arc that fills with the share of clean scans
 * and a count read-out underneath. Never shows a fake 100%, and uses zero blue.
 */
@Composable
fun ProtectionGauge(
    modifier: Modifier = Modifier,
    protection: Float,
    scanned: Int,
    dangerous: Int,
    diameter: Dp = 92.dp,
) {
    val palette = LocalLinkGuardPalette.current
    val animated by animateFloatAsState(
        targetValue = protection.coerceIn(0f, 1f),
        animationSpec = tween(900),
        label = "gauge",
    )
    val arcBrush = when {
        scanned == 0 -> Brush.sweepGradient(listOf(GoldPrimary, GoldLight, GoldPrimary))
        animated >= 0.75f -> Brush.sweepGradient(listOf(GoldPrimary, GoldLight, SafeGreen, GoldPrimary))
        animated >= 0.45f -> Brush.sweepGradient(listOf(GoldDeep, GoldLight, GoldPrimary))
        else -> Brush.sweepGradient(listOf(CriticalRed, Color(0xFFFF8A3D), CriticalRed))
    }
    Box(modifier = modifier.size(diameter), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(diameter)) {
            val stroke = size.minDimension * 0.095f
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = palette.track,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                brush = arcBrush,
                startAngle = 135f,
                sweepAngle = 270f * animated,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(animated * 100).toInt()}%",
                fontFamily = LinkGuardSans,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                color = palette.ink,
            )
            Text(
                text = if (scanned == 0) "غير مُقاس" else "$scanned فحص",
                fontFamily = LinkGuardSans,
                fontSize = 10.sp,
                color = palette.inkSecondary,
            )
        }
    }
}

/** Thin labelled progress bar used for risk score and confidence. */
@Composable
fun MetricBar(
    modifier: Modifier = Modifier,
    value: Float,
    color: Color,
    label: String,
    valueLabel: String,
) {
    val palette = LocalLinkGuardPalette.current
    val animated by animateFloatAsState(
        targetValue = value.coerceIn(0f, 1f),
        animationSpec = tween(800),
        label = "metric",
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, fontFamily = LinkGuardSans, fontSize = 12.5.sp, color = palette.inkSecondary)
            Text(
                valueLabel,
                fontFamily = LinkGuardSans,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = color,
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50))
                .background(palette.track),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(color.copy(alpha = 0.72f), color),
                        ),
                    ),
            )
        }
    }
}

/** Six-dot layer status strip shown while scanning. */
@Composable
fun LayerDotStrip(
    modifier: Modifier = Modifier,
    colors: List<Color>,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        colors.forEach { color ->
            Box(
                modifier = Modifier
                    .size(width = 26.dp, height = 4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(color),
            )
        }
    }
}

/** Compact label/value pair for the domain card. */
@Composable
fun InfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color? = null,
    mono: Boolean = false,
) {
    val palette = LocalLinkGuardPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontFamily = LinkGuardSans,
            fontSize = 12.sp,
            color = palette.inkTertiary,
            modifier = Modifier.width(116.dp),
        )
        Text(
            text = value,
            fontFamily = if (mono) FontFamily.Monospace else LinkGuardSans,
            style = androidx.compose.ui.text.TextStyle(
                textDirection = if (mono) TextDirection.Ltr else TextDirection.Content,
            ),
            fontSize = 12.5.sp,
            color = valueColor ?: palette.ink,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
    }
}

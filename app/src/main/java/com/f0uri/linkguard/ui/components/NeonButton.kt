package com.f0uri.linkguard.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.linkguard.ui.theme.LG
import com.f0uri.linkguard.ui.theme.Palette

/**
 * Exact GitBuild `.btn-gold`:
 * - `background: linear-gradient(160deg, #E9BE5A, #C9962E 60%, #B4831F)`
 * - `color: #2E2103` (dark brown ink)
 * - `border-radius: 18dp`, `min-height: 54dp`, `font-size: 16sp`, `font-weight: 600`
 * - Top specular highlight + warm golden drop shadow
 */
@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    accent: Color = Palette.GoldLight,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.975f else 1f, label = "btn-gold-scale")
    val shape = RoundedCornerShape(18.dp)

    val isDanger = accent == Palette.Danger || accent == Palette.DangerBright
    val fillBrush = if (!enabled) {
        Brush.linearGradient(
            listOf(
                Palette.GoldLight.copy(alpha = 0.42f),
                Palette.Gold.copy(alpha = 0.42f),
            ),
        )
    } else if (isDanger) {
        Brush.linearGradient(
            listOf(Palette.DangerBright, Palette.Danger, Palette.DangerDeep),
        )
    } else {
        // 160deg: top-left to bottom-right (~x: 0.35, y: 1.0)
        Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to Palette.GoldLight,
                0.60f to Palette.Gold,
                1.0f to Palette.GoldDeep,
            ),
            start = Offset.Zero,
            end = Offset(260f, 720f),
        )
    }
    val contentColor = if (isDanger) Color.White else Palette.GoldInk.copy(alpha = if (enabled) 1f else 0.65f)

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (enabled) 14.dp else 0.dp,
                shape = shape,
                ambientColor = Palette.Gold.copy(alpha = 0.55f),
                spotColor = Palette.Gold.copy(alpha = 0.65f),
            )
            .clip(shape)
            .background(fillBrush)
            .drawBehind {
                drawLine(
                    color = Color.White.copy(alpha = if (enabled) 0.48f else 0.18f),
                    start = Offset(18.dp.toPx(), 0.5.dp.toPx()),
                    end = Offset((size.width - 18.dp.toPx()).coerceAtLeast(18.dp.toPx()), 0.5.dp.toPx()),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .defaultMinSize(minHeight = 54.dp)
            .padding(horizontal = 20.dp, vertical = 13.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (leading != null) leading()
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = contentColor,
            )
        }
    }
}

/**
 * Exact GitBuild `.btn-ghost` / `.mini-btn`:
 * - Translucent `--soft-bg` + `1dp --soft-brd`, `15dp`–`18dp` radius
 */
@Composable
fun GhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    color: Color? = null,
    goldenTint: Boolean = false,
) {
    val colors = LG.colors
    val shape = RoundedCornerShape(15.dp)
    val fg = color ?: if (goldenTint) colors.goldText else colors.ink
    val bg = if (goldenTint) Palette.Gold.copy(alpha = 0.10f) else colors.softBg
    val brd = if (goldenTint) Palette.Gold.copy(alpha = 0.38f) else colors.softBorder

    Box(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(1.dp, brd, shape)
            .clickable(onClick = onClick)
            .defaultMinSize(minHeight = 46.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (leading != null) leading()
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = fg,
            )
        }
    }
}

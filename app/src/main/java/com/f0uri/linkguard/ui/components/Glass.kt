package com.f0uri.linkguard.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.f0uri.linkguard.ui.theme.GoldPrimary
import com.f0uri.linkguard.ui.theme.LocalLinkGuardPalette

/** Luxury dark-glass & gold card inspired by QRMaster (.glass). */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    padding: PaddingValues = PaddingValues(18.dp),
    glow: Color? = null,
    glowAlpha: Float = 0.22f,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalLinkGuardPalette.current
    val border = if (glow != null) glow.copy(alpha = 0.48f) else palette.cardBorder
    Box(
        modifier = modifier
            .shadow(
                elevation = if (glow != null) 18.dp else 10.dp,
                shape = shape,
                ambientColor = (glow ?: Color.Black).copy(alpha = if (glow != null) glowAlpha else 0.45f),
                spotColor = (glow ?: GoldPrimary).copy(alpha = if (glow != null) glowAlpha else 0.22f),
            )
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        palette.cardTop,
                        palette.cardBottom,
                    ),
                ),
            )
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(palette.cardHighlight, Color.Transparent),
                ),
            )
            .border(width = 1.dp, color = border, shape = shape)
            .padding(padding),
        content = content,
    )
}

/** Thin golden/semantic glass pill used for badges and labels. */
@Composable
fun GlassPill(
    modifier: Modifier = Modifier,
    color: Color,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .clip(shape)
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.36f), shape)
            .padding(horizontal = 11.dp, vertical = 4.dp),
        content = content,
    )
}

/** Warm golden hairline divider. */
@Composable
fun HairlineDivider(modifier: Modifier = Modifier, alpha: Float = 0.16f, thickness: Dp = 1.dp) {
    val palette = LocalLinkGuardPalette.current
    Box(
        modifier = modifier
            .height(thickness)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        palette.goldText.copy(alpha = alpha),
                        Color.Transparent,
                    ),
                ),
            ),
    )
}

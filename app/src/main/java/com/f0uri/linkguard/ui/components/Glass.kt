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
import com.f0uri.linkguard.ui.theme.DarkGlass
import com.f0uri.linkguard.ui.theme.DarkGlassAlt
import com.f0uri.linkguard.ui.theme.GlassBorder

/** Dark-glass card: subtle top-left highlight, hairline border, soft depth shadow. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    padding: PaddingValues = PaddingValues(18.dp),
    glow: Color? = null,
    glowAlpha: Float = 0.22f,
    content: @Composable BoxScope.() -> Unit,
) {
    val border = if (glow != null) glow.copy(alpha = 0.45f) else GlassBorder
    Box(
        modifier = modifier
            .shadow(
                elevation = if (glow != null) 18.dp else 8.dp,
                shape = shape,
                ambientColor = (glow ?: Color.Black).copy(alpha = if (glow != null) glowAlpha else 0.35f),
                spotColor = (glow ?: Color.Black).copy(alpha = if (glow != null) glowAlpha else 0.45f),
            )
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        DarkGlassAlt.copy(alpha = 0.96f),
                        DarkGlass.copy(alpha = 0.88f),
                    ),
                ),
            )
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.045f), Color.Transparent),
                ),
            )
            .border(width = 1.dp, color = border, shape = shape)
            .padding(padding),
        content = content,
    )
}

/** Thin glass chip used for labels. */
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
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.38f), shape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        content = content,
    )
}

/** Hairline divider tuned for the midnight background. */
@Composable
fun HairlineDivider(modifier: Modifier = Modifier, alpha: Float = 0.09f, thickness: Dp = 1.dp) {
    Box(
        modifier = modifier
            .height(thickness)
            .background(
                Brush.horizontalGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = alpha), Color.Transparent),
                ),
            ),
    )
}

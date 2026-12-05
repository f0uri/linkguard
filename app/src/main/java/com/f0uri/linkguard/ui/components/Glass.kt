package com.f0uri.linkguard.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.linkguard.ui.theme.LG
import com.f0uri.linkguard.ui.theme.Palette

/**
 * Exact GitBuild `.screen-bg` backdrop:
 * - Dark: `#0D1117 -> #090C10` with warm golden radial glows + top dotted mesh fade.
 * - Light: `#FBFAF7 -> #F4F1EA` with warm golden/amber ambient glows + top dotted mesh fade.
 */
@Composable
fun LinkGuardBackdrop(content: @Composable BoxScope.() -> Unit) {
    val colors = LG.colors
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(colors.bg1, colors.bg0),
                ),
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (colors.isDark) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Palette.Gold.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(w * 1.05f, -h * 0.02f),
                        radius = w * 0.85f,
                    ),
                    radius = w * 0.85f,
                    center = Offset(w * 1.05f, -h * 0.02f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Palette.GoldLight.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(-w * 0.12f, h * 0.22f),
                        radius = w * 0.90f,
                    ),
                    radius = w * 0.90f,
                    center = Offset(-w * 0.12f, h * 0.22f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Palette.GoldDeep.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(w * 0.88f, h * 0.95f),
                        radius = w * 0.78f,
                    ),
                    radius = w * 0.78f,
                    center = Offset(w * 0.88f, h * 0.95f),
                )
            } else {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Palette.GoldLight.copy(alpha = 0.38f), Color.Transparent),
                        center = Offset(w * 1.05f, -h * 0.02f),
                        radius = w * 0.85f,
                    ),
                    radius = w * 0.85f,
                    center = Offset(w * 1.05f, -h * 0.02f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Palette.Gold.copy(alpha = 0.26f), Color.Transparent),
                        center = Offset(-w * 0.12f, h * 0.22f),
                        radius = w * 0.90f,
                    ),
                    radius = w * 0.90f,
                    center = Offset(-w * 0.12f, h * 0.22f),
                )
            }

            // Subtle 22dp dotted grid fading out at 42% of screen height (matches `.screen-bg::after`)
            val step = 22.dp.toPx()
            val dotRadius = 1.dp.toPx()
            val maxFadeY = h * 0.42f
            val baseDot = if (colors.isDark) Color.White else Palette.LightInk
            var y = step * 0.5f
            while (y < maxFadeY) {
                val fade = (1f - (y / maxFadeY)).coerceIn(0f, 1f) * (if (colors.isDark) 0.14f else 0.06f)
                var x = step * 0.5f
                while (x < w) {
                    drawCircle(
                        color = baseDot.copy(alpha = fade),
                        radius = dotRadius,
                        center = Offset(x, y),
                    )
                    x += step
                }
                y += step
            }
        }
        content()
    }
}

/**
 * Exact GitBuild `.glass` card:
 * - Translucent `145deg` gradient fill (`rgba(255,255,255,.10) -> .05 -> .07` in dark)
 * - 1dp crisp specular border (`rgba(255,255,255,.14)`)
 * - `24dp`–`28dp` corner radius + top specular highlight hairline
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    accentBorder: Color? = null,
    padding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = LG.colors
    val borderBrush = if (accentBorder != null) {
        Brush.linearGradient(
            listOf(
                accentBorder.copy(alpha = 0.60f),
                colors.border,
                accentBorder.copy(alpha = 0.28f),
            ),
        )
    } else {
        Brush.verticalGradient(
            listOf(
                colors.border,
                colors.border.copy(alpha = if (colors.isDark) 0.08f else 0.65f),
            ),
        )
    }

    val clickableMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.glassBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .drawBehind {
                // Top inner specular highlight (`inset 0 1px 0 rgba(255,255,255,.14)`)
                drawLine(
                    color = Color.White.copy(alpha = if (colors.isDark) 0.14f else 0.85f),
                    start = Offset(24.dp.toPx(), 0.5.dp.toPx()),
                    end = Offset((size.width - 24.dp.toPx()).coerceAtLeast(24.dp.toPx()), 0.5.dp.toPx()),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .then(clickableMod)
            .padding(padding),
        content = content,
    )
}

/**
 * Exact GitBuild `.glass-soft` secondary translucent tile (`18dp` radius).
 */
@Composable
fun GlassSoftCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    padding: PaddingValues = PaddingValues(14.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = LG.colors
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.softBg)
            .border(1.dp, colors.softBorder, shape)
            .then(clickMod)
            .padding(padding),
        content = content,
    )
}

/**
 * Exact GitBuild `.sec-title`:
 * `16sp` Semibold section title on the start + `12.5sp` subtle explanatory `<small>` note on the end.
 */
@Composable
fun GitBuildSectionHeader(
    title: String,
    note: String? = null,
    modifier: Modifier = Modifier,
) {
    val colors = LG.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = colors.ink,
        )
        if (!note.isNullOrBlank()) {
            Text(
                text = note,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Normal,
                ),
                color = colors.inkSubtle,
            )
        }
    }
}

/**
 * Exact GitBuild `.code-pill` status badge (`pill-used` gold, `pill-free` green, `pill-revoked` red).
 */
enum class GitBuildBadgeTone { GOLD, SAFE, DANGER, NEUTRAL }

@Composable
fun GitBuildStatusBadge(
    label: String,
    tone: GitBuildBadgeTone = GitBuildBadgeTone.GOLD,
    modifier: Modifier = Modifier,
) {
    val colors = LG.colors
    val (fg, bg, brd) = when (tone) {
        GitBuildBadgeTone.GOLD -> Triple(
            colors.goldText,
            Palette.Gold.copy(alpha = 0.13f),
            Palette.Gold.copy(alpha = 0.35f),
        )
        GitBuildBadgeTone.SAFE -> Triple(
            if (colors.isDark) Palette.Safe else Palette.SafeDeep,
            Palette.SafeDeep.copy(alpha = 0.14f),
            Palette.SafeDeep.copy(alpha = 0.34f),
        )
        GitBuildBadgeTone.DANGER -> Triple(
            Palette.DangerBright,
            Palette.Danger.copy(alpha = 0.12f),
            Palette.Danger.copy(alpha = 0.38f),
        )
        GitBuildBadgeTone.NEUTRAL -> Triple(
            colors.inkSubtle,
            colors.softBg,
            colors.softBorder,
        )
    }
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(1.dp, brd, shape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = fg,
        )
    }
}

/**
 * Exact GitBuild `.switch`:
 * - `52dp x 32dp` pill track
 * - Active: `linear-gradient(140deg, #E9BE5A, #C9962E)` golden track
 * - Inactive: `--track` with `--soft-brd`
 * - `24dp` crisp white circular thumb (`#FFFFFF`) sliding smoothly by `20dp`
 */
@Composable
fun GitBuildSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val colors = LG.colors
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 23.dp else 3.dp,
        animationSpec = tween(durationMillis = 240),
        label = "gitbuild-switch",
    )
    val shape = RoundedCornerShape(999.dp)
    val trackModifier = if (checked) {
        Modifier.background(
            Brush.linearGradient(listOf(Palette.GoldLight, Palette.Gold)),
            shape,
        )
    } else {
        Modifier
            .background(colors.track, shape)
            .border(1.dp, colors.softBorder, shape)
    }

    Box(
        modifier = modifier
            .width(52.dp)
            .height(32.dp)
            .clip(shape)
            .then(trackModifier)
            .clickable(enabled = enabled) { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(24.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = if (enabled) 1f else 0.55f)),
        )
    }
}

/**
 * Exact GitBuild `.sic3` 38x38dp rounded-12dp icon box with golden tint by default.
 */
@Composable
fun GitBuildRowIcon(
    icon: ImageVector,
    golden: Boolean = true,
    tintOverride: Color? = null,
) {
    val colors = LG.colors
    val shape = RoundedCornerShape(12.dp)
    val bg = if (golden) Palette.Gold.copy(alpha = 0.13f) else colors.softBg
    val brd = if (golden) Palette.Gold.copy(alpha = 0.32f) else colors.softBorder
    val tint = tintOverride ?: if (golden) colors.goldText else colors.inkSubtle

    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(shape)
            .background(bg)
            .border(1.dp, brd, shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp),
        )
    }
}

/**
 * Exact GitBuild `.setrow` inside a grouped `.glass` card (`padding: 18dp 16dp · gap: 12dp`).
 */
@Composable
fun GitBuildRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    goldenIcon: Boolean = true,
    showDivider: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = LG.colors
    val rowMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(rowMod)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GitBuildRowIcon(icon = icon, golden = goldenIcon)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.ink,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.5.sp,
                            lineHeight = 19.sp,
                        ),
                        color = colors.inkSubtle,
                    )
                }
            }
            if (trailing != null) {
                trailing()
            }
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = 1.dp,
                color = colors.line,
            )
        }
    }
}

/** Kept for backward compatibility across screens; styled as GitBuild `.code-pill` / `.mini-btn`. */
@Composable
fun Pill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
) {
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(color.copy(alpha = if (filled) 0.20f else 0.13f))
            .border(1.dp, color.copy(alpha = 0.36f), shape)
            .padding(horizontal = 11.dp, vertical = 5.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = color,
        )
    }
}

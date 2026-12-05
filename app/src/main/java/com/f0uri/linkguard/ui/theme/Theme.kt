package com.f0uri.linkguard.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

/**
 * Exact GitBuild design tokens exposed via `LG.colors`.
 */
data class LinkGuardColors(
    val isDark: Boolean,
    val bg0: Color,
    val bg1: Color,
    val bg2: Color,
    val bg3: Color,
    val surface: Color,
    val surfaceGlass: Color,
    val surfaceGlassMid: Color,
    val surfaceGlassEnd: Color,
    val surfaceGlassStrong: Color,
    val softBg: Color,
    val softBorder: Color,
    val border: Color,
    val borderStrong: Color,
    val line: Color,
    val track: Color,
    val ink: Color,
    val inkSubtle: Color,
    val inkMuted: Color,
    val goldText: Color,
    val goldInk: Color,
    val barBgStart: Color,
    val barBgEnd: Color,
    val barBorder: Color,
    val tabInactive: Color,
    val accent: Color,
    val accentDeep: Color,
    val accentSecondary: Color,
    val glow: Color,
) {
    /** Exact GitBuild `160deg` gold button gradient: `#E9BE5A -> #C9962E 60% -> #B4831F`. */
    val goldGradient: Brush
        get() = Brush.linearGradient(
            0.0f to Palette.GoldLight,
            0.60f to Palette.Gold,
            1.0f to Palette.GoldDeep,
        )

    /** `.glass` linear-gradient(145deg, ...) */
    val glassBrush: Brush
        get() = Brush.linearGradient(
            0.0f to surfaceGlass,
            0.55f to surfaceGlassMid,
            1.0f to surfaceGlassEnd,
        )

    /** `.tabbar` linear-gradient(150deg, ...) */
    val barBrush: Brush
        get() = Brush.linearGradient(
            listOf(barBgStart, barBgEnd),
        )
}

private val DarkLinkGuard = LinkGuardColors(
    isDark = true,
    bg0 = Palette.Bg0,
    bg1 = Palette.Bg1,
    bg2 = Palette.Bg2,
    bg3 = Palette.Bg3,
    surface = Palette.Bg2,
    surfaceGlass = Color(0xFFFFFFFF).copy(alpha = 0.10f),
    surfaceGlassMid = Color(0xFFFFFFFF).copy(alpha = 0.05f),
    surfaceGlassEnd = Color(0xFFFFFFFF).copy(alpha = 0.07f),
    surfaceGlassStrong = Color(0xFF1E2630).copy(alpha = 0.86f),
    softBg = Color(0xFFFFFFFF).copy(alpha = 0.06f),
    softBorder = Color(0xFFFFFFFF).copy(alpha = 0.11f),
    border = Color(0xFFFFFFFF).copy(alpha = 0.14f),
    borderStrong = Palette.Gold.copy(alpha = 0.45f),
    line = Color(0xFFFFFFFF).copy(alpha = 0.08f),
    track = Color(0xFFFFFFFF).copy(alpha = 0.09f),
    ink = Palette.Ink,
    inkSubtle = Palette.InkSubtle,
    inkMuted = Palette.InkMuted,
    goldText = Palette.GoldLight,
    goldInk = Palette.GoldInk,
    barBgStart = Color(0xFF1E2630).copy(alpha = 0.86f),
    barBgEnd = Color(0xFF10151C).copy(alpha = 0.90f),
    barBorder = Color(0xFFFFFFFF).copy(alpha = 0.13f),
    tabInactive = Color(0xFF8F8676),
    accent = Palette.GoldLight,
    accentDeep = Palette.Gold,
    accentSecondary = Palette.GoldDeep,
    glow = Palette.Gold.copy(alpha = 0.22f),
)

private val LightLinkGuard = LinkGuardColors(
    isDark = false,
    bg0 = Palette.LightBg0,
    bg1 = Palette.LightBg1,
    bg2 = Palette.LightBg2,
    bg3 = Palette.LightBg3,
    surface = Color.White,
    surfaceGlass = Color(0xFFFFFFFF).copy(alpha = 0.76f),
    surfaceGlassMid = Color(0xFFFFFFFF).copy(alpha = 0.52f),
    surfaceGlassEnd = Color(0xFFFFFFFF).copy(alpha = 0.62f),
    surfaceGlassStrong = Color(0xFFFFFFFF).copy(alpha = 0.92f),
    softBg = Color(0xFFFFFFFF).copy(alpha = 0.55f),
    softBorder = Color(0xFFFFFFFF).copy(alpha = 0.80f),
    border = Color(0xFFFFFFFF).copy(alpha = 0.90f),
    borderStrong = Palette.Gold.copy(alpha = 0.42f),
    line = Color(0xFF151C24).copy(alpha = 0.08f),
    track = Color(0xFF151C24).copy(alpha = 0.09f),
    ink = Palette.LightInk,
    inkSubtle = Palette.LightInkSubtle,
    inkMuted = Palette.LightInkMuted,
    goldText = Palette.GoldTextLight,
    goldInk = Palette.GoldInk,
    barBgStart = Color(0xFFFFFFFF).copy(alpha = 0.84f),
    barBgEnd = Color(0xFFFFFFFF).copy(alpha = 0.68f),
    barBorder = Color(0xFFFFFFFF).copy(alpha = 0.95f),
    tabInactive = Color(0xFF8F8676),
    accent = Palette.Gold,
    accentDeep = Palette.GoldDeep,
    accentSecondary = Palette.GoldLight,
    glow = Palette.GoldLight.copy(alpha = 0.36f),
)

val LocalLinkGuardColors = staticCompositionLocalOf { DarkLinkGuard }

private val DarkColorScheme = darkColorScheme(
    primary = Palette.GoldLight,
    onPrimary = Palette.GoldInk,
    secondary = Palette.Gold,
    onSecondary = Palette.GoldInk,
    tertiary = Palette.GoldDeep,
    background = Palette.Bg1,
    onBackground = Palette.Ink,
    surface = Palette.Bg2,
    onSurface = Palette.Ink,
    surfaceVariant = Palette.Bg3,
    onSurfaceVariant = Palette.InkSubtle,
    error = Palette.DangerBright,
    onError = Color.White,
    outline = Color(0xFFFFFFFF).copy(alpha = 0.14f),
)

private val LightColorScheme = lightColorScheme(
    primary = Palette.Gold,
    onPrimary = Palette.GoldInk,
    secondary = Palette.GoldLight,
    onSecondary = Palette.GoldInk,
    tertiary = Palette.GoldDeep,
    background = Palette.LightBg1,
    onBackground = Palette.LightInk,
    surface = Color.White,
    onSurface = Palette.LightInk,
    surfaceVariant = Palette.LightBg3,
    onSurfaceVariant = Palette.LightInkSubtle,
    error = Palette.Danger,
    onError = Color.White,
    outline = Color(0xFF151C24).copy(alpha = 0.12f),
)

object LG {
    val colors: LinkGuardColors
        @Composable
        @ReadOnlyComposable
        get() = LocalLinkGuardColors.current
}

@Composable
fun LinkGuardTheme(
    darkTheme: Boolean = true,
    forceRtl: Boolean = true,
    content: @Composable () -> Unit,
) {
    val lgColors = if (darkTheme) DarkLinkGuard else LightLinkGuard
    val material = if (darkTheme) DarkColorScheme else LightColorScheme
    val direction = if (forceRtl) LayoutDirection.Rtl else LocalLayoutDirection.current

    CompositionLocalProvider(
        LocalLinkGuardColors provides lgColors,
        LocalLayoutDirection provides direction,
    ) {
        MaterialTheme(
            colorScheme = material,
            typography = LinkGuardTypography,
            content = content,
        )
    }
}

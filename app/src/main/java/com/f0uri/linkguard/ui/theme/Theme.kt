package com.f0uri.linkguard.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat

data class LinkGuardPalette(
    val isDark: Boolean,
    val bgMain: Color,
    val ink: Color,
    val inkSecondary: Color,
    val inkTertiary: Color,
    val goldText: Color,
    val goldIcon: Color,
    val line: Color,
    val track: Color,
    val cardTop: Color,
    val cardBottom: Color,
    val cardHighlight: Color,
    val cardBorder: Color,
    val inputBg: Color,
    val inputBorder: Color,
    val secBtnTop: Color,
    val secBtnBottom: Color,
    val secBtnBorder: Color,
    val barTop: Color,
    val barBottom: Color,
    val barBorder: Color,
)

val DarkGoldPalette = LinkGuardPalette(
    isDark = true,
    bgMain = ObsidianDark,
    ink = TextPrimary,
    inkSecondary = TextSecondary,
    inkTertiary = TextTertiary,
    goldText = GoldLight,
    goldIcon = GoldLight,
    line = Color(0x22E9BE5A),
    track = Color(0x26E9BE5A),
    cardTop = Color(0xFF1B212A),
    cardBottom = Color(0xFF12171E),
    cardHighlight = Color(0x1AE9BE5A),
    cardBorder = GlassBorder,
    inputBg = Color(0x0DFFFFFF),
    inputBorder = Color(0x3DE9BE5A),
    secBtnTop = Color(0x26E9BE5A),
    secBtnBottom = Color(0x14C9962E),
    secBtnBorder = Color(0x4DE9BE5A),
    barTop = BarGlassTop,
    barBottom = BarGlassBottom,
    barBorder = BarBorder,
)

val LightGoldPalette = LinkGuardPalette(
    isDark = false,
    bgMain = IvoryLight,
    ink = LightInk,
    inkSecondary = LightInkSecondary,
    inkTertiary = LightInkTertiary,
    goldText = GoldTextLight,
    goldIcon = Color(0xFFB6841C),
    line = Color(0x22A87918),
    track = Color(0x22A87918),
    cardTop = Color(0xE8FFFFFF),
    cardBottom = Color(0xCCFAF5EA),
    cardHighlight = Color(0xFFFFFFFF),
    cardBorder = Color(0x52C9962E),
    inputBg = Color(0xBAFFFFFF),
    inputBorder = Color(0x47C9962E),
    secBtnTop = Color(0xEBFFFFFF),
    secBtnBottom = Color(0xCCF9F3E5),
    secBtnBorder = Color(0x5CC9962E),
    barTop = Color(0xE6FFFCF5),
    barBottom = Color(0xD6F8EFDA),
    barBorder = Color(0x8CE9BE5A),
)

val LocalLinkGuardPalette = staticCompositionLocalOf { DarkGoldPalette }

private val LinkGuardDarkColors = darkColorScheme(
    primary = GoldLight,
    onPrimary = GoldInk,
    primaryContainer = GoldMuted,
    onPrimaryContainer = Color(0xFFFFEAB8),
    secondary = GoldPrimary,
    onSecondary = GoldInk,
    tertiary = GoldDeep,
    background = ObsidianDark,
    onBackground = TextPrimary,
    surface = ObsidianCard,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    outlineVariant = Color(0x22E9BE5A),
    error = CriticalRed,
    onError = Color(0xFF2B0007),
    errorContainer = Color(0xFF3D0A15),
    onErrorContainer = Color(0xFFFFD9DF),
)

private val LinkGuardLightColors = lightColorScheme(
    primary = GoldPrimary,
    onPrimary = GoldInk,
    primaryContainer = Color(0xFFF6E7BF),
    onPrimaryContainer = LightInk,
    secondary = GoldDeep,
    onSecondary = Color.White,
    tertiary = GoldLight,
    background = IvoryLight,
    onBackground = LightInk,
    surface = IvoryCard,
    onSurface = LightInk,
    surfaceVariant = IvoryElevated,
    onSurfaceVariant = LightInkSecondary,
    outline = Color(0x47C9962E),
    outlineVariant = Color(0x24A87918),
    error = CriticalRed,
    onError = Color.White,
)

/** Signature vertical background wash (#0D1117). */
val ObsidianBackgroundBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF0D1117),
        Color(0xFF0F131A),
        Color(0xFF0B0E13),
    ),
)

/** Signature golden gradient (#E9BE5A -> #C9962E) matching QRMaster. */
val GoldActionBrush = Brush.linearGradient(
    colors = listOf(GoldLight, GoldPrimary),
)

val GoldActionPressedBrush = Brush.linearGradient(
    colors = listOf(GoldPrimary, GoldPressed),
)

/** Glass gradient used on cards. */
val GlassBrush = Brush.verticalGradient(
    colors = listOf(GlassFillTop, GlassFillBottom),
)

@Composable
fun LinkGuardTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) LinkGuardDarkColors else LinkGuardLightColors
    val palette = if (darkTheme) DarkGoldPalette else LightGoldPalette
    val view = LocalView.current
    val context = LocalContext.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (context as? Activity)?.window ?: return@SideEffect
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }
    CompositionLocalProvider(
        LocalLinkGuardPalette provides palette,
        LocalLayoutDirection provides LayoutDirection.Rtl,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LinkGuardTypography,
            content = content,
        )
    }
}

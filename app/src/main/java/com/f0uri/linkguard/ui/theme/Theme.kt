package com.f0uri.linkguard.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LinkGuardDarkColors = darkColorScheme(
    primary = EmeraldNeon,
    onPrimary = Color(0xFF00281A),
    primaryContainer = EmeraldMuted,
    onPrimaryContainer = Color(0xFFCBFFE8),
    secondary = IceBlue,
    onSecondary = Color(0xFF001B33),
    tertiary = EmeraldDeep,
    background = MidnightNavy,
    onBackground = TextPrimary,
    surface = MidnightNavyCard,
    onSurface = TextPrimary,
    surfaceVariant = MidnightNavyElevated,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    outlineVariant = Color(0x14FFFFFF),
    error = CriticalRed,
    onError = Color(0xFF2B0007),
    errorContainer = Color(0xFF3D0A15),
    onErrorContainer = Color(0xFFFFD9DF),
)

/** Signature vertical wash used behind every screen. */
val MidnightBackgroundBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF060B18),
        Color(0xFF080F1E),
        Color(0xFF04070F),
    ),
)

/** Neon emerald to ice-blue gradient for primary actions. */
val NeonActionBrush = Brush.horizontalGradient(
    colors = listOf(Color(0xFF1BE39A), Color(0xFF2BFFA6), Color(0xFF6CF0FF)),
)

/** Softer glass gradient used on cards. */
val GlassBrush = Brush.verticalGradient(
    colors = listOf(GlassFillTop, GlassFillBottom),
)

@Composable
fun LinkGuardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // The product is dark-first by design; the light scheme is never used.
    val colorScheme = LinkGuardDarkColors
    val view = LocalView.current
    val context = LocalContext.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (context as? Activity)?.window ?: return@SideEffect
            WindowCompat.setDecorFitsSystemWindows(window, false)
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = LinkGuardTypography,
        content = content,
    )
}

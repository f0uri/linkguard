package com.f0uri.linkguard.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Exact GitBuild palette (f0uri/GitBuild):
 * - Dark screen background: #0D1117 -> #090C10
 * - Light screen background: #F7F5F0 (#FBFAF7 -> #F4F1EA)
 * - Gold gradient: #E9BE5A -> #C9962E -> #B4831F (160deg)
 * - Dark brown button ink: #2E2103
 * - Strictly ZERO blue anywhere.
 */
object Palette {
    // Dark canvas (#0D1117)
    val Bg0 = Color(0xFF090C10)
    val Bg1 = Color(0xFF0D1117)
    val Bg2 = Color(0xFF141B23)
    val Bg3 = Color(0xFF1C2530)

    // Light canvas (#F7F5F0)
    val LightBg0 = Color(0xFFF4F1EA)
    val LightBg1 = Color(0xFFF7F5F0)
    val LightBg2 = Color(0xFFFBFAF7)
    val LightBg3 = Color(0xFFEDE8DF)

    // Gold brand tokens (#E9BE5A -> #C9962E -> #B4831F, ink #2E2103)
    val GoldLight = Color(0xFFE9BE5A)
    val Gold = Color(0xFFC9962E)
    val GoldDeep = Color(0xFFB4831F)
    val GoldTextLight = Color(0xFF9A7414)
    val GoldInk = Color(0xFF2E2103)

    // Semantic aliases preserved for existing references
    val Cyan = GoldLight
    val CyanDeep = Gold
    val CyanGlow = GoldLight
    val Violet = Gold
    val Magenta = GoldDeep

    // Verdicts — GitBuild semantic tokens
    val Safe = Color(0xFF4ADE80)
    val SafeDeep = Color(0xFF128A3E)
    val Caution = Color(0xFFE9BE5A)
    val CautionDeep = Color(0xFFC9962E)
    val Warn = Color(0xFFE38D32)
    val WarnDeep = Color(0xFFC06C19)
    val Danger = Color(0xFFCF3F3A)
    val DangerBright = Color(0xFFF85149)
    val DangerDeep = Color(0xFFB42318)
    val Critical = Color(0xFFF85149)

    // Dark ink
    val Ink = Color(0xFFEEF2F6)
    val InkSubtle = Color(0xFF9AA7B4)
    val InkMuted = Color(0xFF8B97A1)

    // Light ink
    val LightInk = Color(0xFF151C24)
    val LightInkSubtle = Color(0xFF5B6874)
    val LightInkMuted = Color(0xFF8B97A1)
}

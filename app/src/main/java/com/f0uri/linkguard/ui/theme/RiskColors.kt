package com.f0uri.linkguard.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.f0uri.linkguard.engine.model.LayerStatus
import com.f0uri.linkguard.engine.model.RiskLevel
import com.f0uri.linkguard.engine.model.Severity

data class RiskVisual(
    val fg: Color,
    val bg: Color,
    val border: Color,
    val gradient: Brush,
)

fun RiskLevel.visual(): RiskVisual = when (this) {
    RiskLevel.SAFE -> RiskVisual(
        fg = Palette.Safe,
        bg = Palette.Safe.copy(alpha = 0.13f),
        border = Palette.Safe.copy(alpha = 0.35f),
        gradient = Brush.horizontalGradient(listOf(Palette.Safe, Palette.SafeDeep)),
    )
    RiskLevel.LOW -> RiskVisual(
        fg = Palette.GoldLight,
        bg = Palette.Gold.copy(alpha = 0.13f),
        border = Palette.Gold.copy(alpha = 0.35f),
        gradient = Brush.horizontalGradient(listOf(Palette.GoldLight, Palette.Gold)),
    )
    RiskLevel.MEDIUM -> RiskVisual(
        fg = Palette.Warn,
        bg = Palette.Warn.copy(alpha = 0.13f),
        border = Palette.Warn.copy(alpha = 0.38f),
        gradient = Brush.horizontalGradient(listOf(Palette.Warn, Palette.WarnDeep)),
    )
    RiskLevel.HIGH -> RiskVisual(
        fg = Palette.DangerBright,
        bg = Palette.Danger.copy(alpha = 0.13f),
        border = Palette.Danger.copy(alpha = 0.42f),
        gradient = Brush.horizontalGradient(listOf(Palette.DangerBright, Palette.Danger)),
    )
    RiskLevel.CRITICAL -> RiskVisual(
        fg = Palette.Critical,
        bg = Palette.Danger.copy(alpha = 0.16f),
        border = Palette.Critical.copy(alpha = 0.50f),
        gradient = Brush.horizontalGradient(listOf(Palette.Critical, Palette.DangerDeep)),
    )
}

fun LayerStatus.color(): Color = when (this) {
    LayerStatus.PASSED -> Palette.GoldLight
    LayerStatus.WARNING -> Palette.Warn
    LayerStatus.FAILED -> Palette.DangerBright
    LayerStatus.SKIPPED -> Palette.InkMuted
}

fun Severity.color(): Color = when (this) {
    Severity.INFO -> Palette.GoldLight
    Severity.LOW -> Palette.Safe
    Severity.MEDIUM -> Palette.Warn
    Severity.HIGH -> Palette.DangerBright
    Severity.CRITICAL -> Palette.Critical
}

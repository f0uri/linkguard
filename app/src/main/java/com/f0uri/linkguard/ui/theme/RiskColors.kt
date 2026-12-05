package com.f0uri.linkguard.ui.theme

import androidx.compose.ui.graphics.Color
import com.f0uri.linkguard.engine.model.LayerStatus
import com.f0uri.linkguard.engine.model.RiskLevel
import com.f0uri.linkguard.engine.model.Severity

fun RiskLevel.color(): Color = when (this) {
    RiskLevel.SAFE -> SafeGreen
    RiskLevel.LOW -> LowGreen
    RiskLevel.MEDIUM -> MediumAmber
    RiskLevel.HIGH -> HighOrange
    RiskLevel.CRITICAL -> CriticalRed
}

fun Severity.color(): Color = when (this) {
    Severity.INFO -> TextSecondary
    Severity.LOW -> LowGreen
    Severity.MEDIUM -> MediumAmber
    Severity.HIGH -> HighOrange
    Severity.CRITICAL -> CriticalRed
}

fun LayerStatus.color(): Color = when (this) {
    LayerStatus.PASSED -> SafeGreen
    LayerStatus.WARNING -> MediumAmber
    LayerStatus.FAILED -> CriticalRed
    LayerStatus.SKIPPED -> TextTertiary
}

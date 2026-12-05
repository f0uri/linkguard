package com.f0uri.linkguard.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.linkguard.ui.theme.GoldActionBrush
import com.f0uri.linkguard.ui.theme.GoldActionPressedBrush
import com.f0uri.linkguard.ui.theme.GoldInk
import com.f0uri.linkguard.ui.theme.GoldLight
import com.f0uri.linkguard.ui.theme.GoldPrimary
import com.f0uri.linkguard.ui.theme.LinkGuardSans
import com.f0uri.linkguard.ui.theme.LocalLinkGuardPalette

/** Royal Gold gradient (#E9BE5A -> #C9962E) shared by primary actions. */
val PrimaryGradient = GoldActionBrush

/**
 * Primary golden CTA button ("فحص الآن") inspired by QRMaster's .btn-gold:
 * #E9BE5A -> #C9962E gradient, warm golden glow, dark-gold ink (#221802) for crisp contrast.
 */
@Composable
fun NeonScanButton(
    modifier: Modifier = Modifier,
    text: String = "فحص الآن",
    loading: Boolean = false,
    enabled: Boolean = true,
    icon: ImageVector? = LgIcons.ShieldCheck,
    onClick: () -> Unit,
) {
    val palette = LocalLinkGuardPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pulse = rememberInfiniteTransition(label = "goldPulse")
    val breath by pulse.animateFloat(
        initialValue = 0.52f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath",
    )

    val shape = RoundedCornerShape(18.dp)
    val scale by animatePressScale(pressed)
    val disabledBrush = Brush.horizontalGradient(
        listOf(
            palette.track,
            palette.track,
        ),
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .scale(scale),
        contentAlignment = Alignment.Center,
    ) {
        // Warm golden ambient bloom behind the CTA.
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(48.dp)
                .offset(y = 5.dp)
                .blur(20.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                .alpha(if (enabled) 0.45f * breath + 0.15f else 0.06f)
                .background(PrimaryGradient, shape),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .shadow(
                    elevation = if (enabled) 12.dp else 0.dp,
                    shape = shape,
                    ambientColor = GoldPrimary.copy(alpha = 0.55f),
                    spotColor = GoldPrimary.copy(alpha = 0.68f),
                )
                .clip(shape)
                .background(
                    when {
                        !enabled -> disabledBrush
                        pressed -> GoldActionPressedBrush
                        else -> GoldActionBrush
                    },
                )
                .border(
                    width = 1.dp,
                    color = if (enabled) Color(0x66FFF5DA) else palette.line,
                    shape = shape,
                )
                .clickable(
                    interactionSource = interaction,
                    indication = ripple(color = GoldInk),
                    enabled = enabled && !loading,
                    role = Role.Button,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(19.dp),
                        color = GoldInk,
                        strokeWidth = 2.3.dp,
                    )
                    Box(Modifier.size(9.dp))
                    Text(
                        text = text,
                        fontFamily = LinkGuardSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = GoldInk,
                    )
                } else {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (enabled) GoldInk else palette.inkTertiary,
                            modifier = Modifier.size(20.dp),
                        )
                        Box(Modifier.size(8.dp))
                    }
                    Text(
                        text = text,
                        fontFamily = LinkGuardSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = if (enabled) GoldInk else palette.inkTertiary,
                    )
                }
            }
        }
    }
}

/** Secondary golden-glass action button matching QRMaster's .btn / .mini-btn. */
@Composable
fun GlassActionButton(
    modifier: Modifier = Modifier,
    text: String,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    accent: Color = GoldLight,
    height: Dp = 46.dp,
    onClick: () -> Unit,
) {
    val palette = LocalLinkGuardPalette.current
    val shape = RoundedCornerShape(15.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animatePressScale(pressed)

    val isDefaultGold = accent == GoldLight || accent == GoldPrimary
    val bgBrush = when {
        !enabled -> Brush.verticalGradient(listOf(palette.inputBg, palette.inputBg))
        pressed && isDefaultGold -> GoldActionPressedBrush
        isDefaultGold -> Brush.linearGradient(listOf(palette.secBtnTop, palette.secBtnBottom))
        else -> Brush.linearGradient(listOf(accent.copy(alpha = 0.16f), accent.copy(alpha = 0.08f)))
    }
    val borderColor = when {
        !enabled -> palette.line
        isDefaultGold -> palette.secBtnBorder
        else -> accent.copy(alpha = 0.42f)
    }
    val contentColor = when {
        !enabled -> palette.inkTertiary
        pressed && isDefaultGold -> GoldInk
        isDefaultGold -> palette.goldText
        else -> accent
    }

    Box(
        modifier = modifier
            .height(height)
            .scale(scale)
            .clip(shape)
            .background(bgBrush)
            .border(1.dp, borderColor, shape)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = accent),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 13.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp),
                )
                Box(Modifier.size(7.dp))
            }
            Text(
                text = text,
                fontFamily = LinkGuardSans,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun animatePressScale(pressed: Boolean) =
    animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = tween(120),
        label = "pressScale",
    )

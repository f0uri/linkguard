package com.f0uri.linkguard.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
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
import com.f0uri.linkguard.ui.theme.EmeraldNeon
import com.f0uri.linkguard.ui.theme.IceBlue
import com.f0uri.linkguard.ui.theme.LinkGuardMono
import com.f0uri.linkguard.ui.theme.LinkGuardSans

/** Emerald → mint → ice gradient shared by the primary actions. */
val PrimaryGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF12D48C), Color(0xFF2BFFA6), Color(0xFF7BEBFF)),
)

/**
 * The signature SCAN NOW button: neon gradient, breathing bloom and a dark inner
 * label so the glow never hurts readability.
 */
@Composable
fun NeonScanButton(
    modifier: Modifier = Modifier,
    text: String = "SCAN NOW",
    loading: Boolean = false,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pulse = rememberInfiniteTransition(label = "neonPulse")
    val breath by pulse.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath",
    )

    val shape = RoundedCornerShape(20.dp)
    val scale by animatePressScale(pressed)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(62.dp)
            .scale(scale),
        contentAlignment = Alignment.Center,
    ) {
        // Bloom (not clipped, sits behind the button).
        Box(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .height(56.dp)
                .offset(y = 4.dp)
                .blur(22.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                .alpha(if (enabled) 0.55f * breath + 0.2f else 0.12f)
                .background(PrimaryGradient, shape),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = shape,
                    ambientColor = EmeraldNeon.copy(alpha = 0.55f),
                    spotColor = EmeraldNeon.copy(alpha = 0.65f),
                )
                .clip(shape)
                .background(if (enabled) PrimaryGradient else Brush.horizontalGradient(listOf(Color(0xFF1B2A3F), Color(0xFF243349))))
                .border(1.dp, Color.White.copy(alpha = if (enabled) 0.35f else 0.08f), shape)
                .clickable(
                    interactionSource = interaction,
                    indication = ripple(color = Color(0xFF06281C)),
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
                        modifier = Modifier.size(20.dp),
                        color = Color(0xFF04241A),
                        strokeWidth = 2.4.dp,
                    )
                } else {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color(0xFF04241A),
                            modifier = Modifier.size(20.dp),
                        )
                        Box(Modifier.size(8.dp))
                    }
                    Text(
                        text = text,
                        fontFamily = LinkGuardMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        letterSpacing = 3.sp,
                        color = Color(0xFF04241A),
                    )
                }
            }
        }
    }
}

/** Secondary glass action (paste, copy, rescan…). */
@Composable
fun GlassActionButton(
    modifier: Modifier = Modifier,
    text: String,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    accent: Color = IceBlue,
    height: Dp = 46.dp,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animatePressScale(pressed)
    Box(
        modifier = modifier
            .height(height)
            .scale(scale)
            .clip(shape)
            .background(Color.White.copy(alpha = if (enabled) 0.06f else 0.03f))
            .border(1.dp, accent.copy(alpha = if (enabled) 0.32f else 0.12f), shape)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = accent),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) accent else accent.copy(alpha = 0.4f),
                    modifier = Modifier.size(16.dp),
                )
                Box(Modifier.size(7.dp))
            }
            Text(
                text = text,
                fontFamily = LinkGuardSans,
                fontWeight = FontWeight.Medium,
                fontSize = 13.5.sp,
                color = if (enabled) Color.White.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.35f),
            )
        }
    }
}

@Composable
private fun animatePressScale(pressed: Boolean) =
    androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = tween(120),
        label = "pressScale",
    )

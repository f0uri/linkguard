package com.f0uri.linkguard.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.linkguard.ui.theme.GoldActionBrush
import com.f0uri.linkguard.ui.theme.GoldActionPressedBrush
import com.f0uri.linkguard.ui.theme.GoldInk
import com.f0uri.linkguard.ui.theme.GoldLight
import com.f0uri.linkguard.ui.theme.GoldPrimary
import com.f0uri.linkguard.ui.theme.LinkGuardSans
import com.f0uri.linkguard.ui.theme.LocalLinkGuardPalette

/**
 * Obsidian (#0D1117) or warm ivory backdrop with subtle radial gold ambient blooms
 * and micro-dot grid, matching QRMaster's .screen-bg. Zero blue.
 */
@Composable
fun MidnightBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val palette = LocalLinkGuardPalette.current
    Box(modifier = modifier.fillMaxSize().background(palette.bgMain)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val topGlowAlpha = if (palette.isDark) 0.17f else 0.34f
            val sideGlowAlpha = if (palette.isDark) 0.11f else 0.24f
            val bottomGlowAlpha = if (palette.isDark) 0.09f else 0.18f

            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(GoldLight.copy(alpha = topGlowAlpha), Color.Transparent),
                    center = Offset(size.width * 0.92f, 0f),
                    radius = size.width * 0.85f,
                ),
                size = Size(size.width, size.height * 0.55f),
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(GoldPrimary.copy(alpha = sideGlowAlpha), Color.Transparent),
                    center = Offset(size.width * 0.05f, size.height * 0.32f),
                    radius = size.width * 0.78f,
                ),
                size = size,
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(GoldPrimary.copy(alpha = bottomGlowAlpha), Color.Transparent),
                    center = Offset(size.width * 0.80f, size.height * 0.96f),
                    radius = size.width * 0.70f,
                ),
                size = size,
            )
        }
        content()
    }
}

/** Rounded-square golden glass icon button matching QRMaster's .iconbtn. */
@Composable
fun IconPill(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    size: Int = 42,
) {
    val palette = LocalLinkGuardPalette.current
    val resolvedTint = tint ?: palette.goldIcon
    val shape = RoundedCornerShape(14.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.94f else 1f, tween(120), label = "iconBtnScale")

    Box(
        modifier = modifier
            .size(size.dp)
            .scale(scale)
            .clip(shape)
            .background(
                if (pressed) GoldActionPressedBrush
                else Brush.linearGradient(listOf(palette.secBtnTop, palette.secBtnBottom)),
            )
            .border(1.dp, palette.secBtnBorder, shape)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = GoldLight),
                role = Role.Button,
                onClick = onClick,
            )
            .padding((size * 0.25f).dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (pressed) GoldInk else resolvedTint,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/** Top header for secondary screens (report, history, settings). */
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val palette = LocalLinkGuardPalette.current
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            IconPill(icon = LgIcons.ArrowBack, contentDescription = "رجوع", onClick = onBack)
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = palette.ink,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary,
                )
            }
        }
        trailing?.invoke()
    }
}

data class GoldenTabItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val badgeDot: Boolean = false,
)

/**
 * Floating pill-shaped golden bottom tab bar matching QRMaster (.tabbar):
 * rounded 999dp capsule, frosted dark-gold glass container, and a solid #E9BE5A -> #C9962E
 * pill highlight on the active tab.
 */
@Composable
fun GoldenFloatingTabBar(
    items: List<GoldenTabItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLinkGuardPalette.current
    val outerShape = RoundedCornerShape(999.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 24.dp,
                shape = outerShape,
                ambientColor = Color.Black.copy(alpha = 0.78f),
                spotColor = GoldPrimary.copy(alpha = 0.35f),
            )
            .clip(outerShape)
            .background(Brush.linearGradient(listOf(palette.barTop, palette.barBottom)))
            .border(1.dp, palette.barBorder, outerShape)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            val selected = item.id == selectedId
            val interaction = remember { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            val scale by animateFloatAsState(if (pressed) 0.95f else 1f, tween(140), label = "tabScale")
            val itemShape = RoundedCornerShape(999.dp)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .scale(scale)
                    .then(
                        if (selected) {
                            Modifier.shadow(
                                elevation = 10.dp,
                                shape = itemShape,
                                ambientColor = GoldPrimary.copy(alpha = 0.65f),
                                spotColor = GoldPrimary.copy(alpha = 0.75f),
                            )
                        } else {
                            Modifier
                        },
                    )
                    .clip(itemShape)
                    .background(
                        when {
                            selected && pressed -> GoldActionPressedBrush
                            selected -> GoldActionBrush
                            pressed -> Brush.verticalGradient(
                                listOf(GoldPrimary.copy(alpha = 0.22f), GoldPrimary.copy(alpha = 0.22f)),
                            )
                            else -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                        },
                    )
                    .then(
                        if (selected) {
                            Modifier.border(1.dp, Color(0x88FFF5DA), itemShape)
                        } else {
                            Modifier
                        },
                    )
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        role = Role.Tab,
                        onClick = { onSelect(item.id) },
                    )
                    .padding(vertical = 5.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (selected) GoldInk else palette.goldText,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        fontFamily = LinkGuardSans,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        color = if (selected) GoldInk else palette.goldText,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

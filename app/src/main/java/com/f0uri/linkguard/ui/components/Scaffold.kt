package com.f0uri.linkguard.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.linkguard.ui.theme.LG
import com.f0uri.linkguard.ui.theme.Palette

data class NavTab(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val hasBadge: Boolean = false,
)

/**
 * Exact GitBuild floating bottom pill bar (`.tabbar`) + persistent top bar:
 * - Floating pill bar at the bottom (`16dp` side margins, `14dp` bottom inset, `26dp` radius,
 *   `8dp` inner padding, frosted glass `barBrush` + `1dp barBorder`).
 * - Active tab (`button.sel`): `160deg` `#E9BE5A -> #C9962E 65% -> #B4831F` gold pill (`19dp` radius),
 *   lifted upward (`-4dp`), `#2E2103` dark brown bold label & icon, warm golden drop shadow.
 * - Inactive tabs: `#8F8676` muted warm stone.
 */
@Composable
fun FloatingShell(
    tabs: List<NavTab>,
    selectedId: String,
    onSelect: (String) -> Unit,
    topBar: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    LinkGuardBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (topBar != null) {
                    Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                        topBar()
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    content(PaddingValues(bottom = 112.dp))
                }
            }

            GitBuildFloatingTabBar(
                tabs = tabs,
                selectedId = selectedId,
                onSelect = onSelect,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            )
        }
    }
}

@Composable
private fun GitBuildFloatingTabBar(
    tabs: List<NavTab>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LG.colors
    val barShape = RoundedCornerShape(26.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 24.dp,
                shape = barShape,
                ambientColor = Color.Black.copy(alpha = if (colors.isDark) 0.70f else 0.24f),
                spotColor = Color.Black.copy(alpha = if (colors.isDark) 0.70f else 0.24f),
            )
            .clip(barShape)
            .background(colors.barBrush)
            .border(1.dp, colors.barBorder, barShape)
            .drawBehind {
                drawLine(
                    color = Color.White.copy(alpha = if (colors.isDark) 0.16f else 0.90f),
                    start = Offset(26.dp.toPx(), 0.5.dp.toPx()),
                    end = Offset((size.width - 26.dp.toPx()).coerceAtLeast(26.dp.toPx()), 0.5.dp.toPx()),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEach { tab ->
            val selected = tab.id == selectedId
            val interaction = remember { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            val scale by animateFloatAsState(if (pressed) 0.93f else 1f, label = "tab-scale")
            val liftY by animateDpAsState(
                targetValue = if (selected) (-4).dp else 0.dp,
                animationSpec = tween(260),
                label = "tab-lift",
            )
            val tint by animateColorAsState(
                targetValue = if (selected) Palette.GoldInk else colors.tabInactive,
                animationSpec = tween(220),
                label = "tab-tint",
            )
            val tabShape = RoundedCornerShape(19.dp)

            val selectedMod = if (selected) {
                Modifier
                    .shadow(
                        elevation = 12.dp,
                        shape = tabShape,
                        ambientColor = Palette.Gold.copy(alpha = 0.65f),
                        spotColor = Palette.Gold.copy(alpha = 0.75f),
                    )
                    .clip(tabShape)
                    .background(
                        Brush.linearGradient(
                            colorStops = arrayOf(
                                0.0f to Palette.GoldLight,
                                0.65f to Palette.Gold,
                                1.0f to Palette.GoldDeep,
                            ),
                            start = Offset.Zero,
                            end = Offset(120f, 320f),
                        ),
                    )
                    .drawBehind {
                        drawLine(
                            color = Color.White.copy(alpha = 0.55f),
                            start = Offset(14.dp.toPx(), 0.5.dp.toPx()),
                            end = Offset((size.width - 14.dp.toPx()).coerceAtLeast(14.dp.toPx()), 0.5.dp.toPx()),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }
            } else {
                Modifier.clip(tabShape)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .offset(y = liftY)
                    .scale(scale)
                    .then(selectedMod)
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = { onSelect(tab.id) },
                    )
                    .padding(vertical = 8.dp, horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Box {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = tint,
                        modifier = Modifier.size(20.dp),
                    )
                    if (tab.hasBadge && !selected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 5.dp, y = (-2).dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(colors.goldText),
                        )
                    }
                }
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = tint,
                    maxLines = 1,
                )
            }
        }
    }
}

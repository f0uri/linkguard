package com.f0uri.linkguard.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.linkguard.R
import com.f0uri.linkguard.ui.theme.LG
import com.f0uri.linkguard.ui.theme.Palette

/**
 * Uncropped golden icon #3 inside a GitBuild rounded tile (`44dp` / `15dp` radius by default).
 */
@Composable
fun ShieldBrandMark(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val corner = (size.value * 0.34f).dp
    val shape = RoundedCornerShape(corner)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Brush.linearGradient(listOf(Palette.GoldLight, Palette.Gold)))
            .border(1.dp, Color.White.copy(alpha = 0.25f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.linkguard_logo),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/**
 * Exact GitBuild `.appbar`:
 * - Leading `.who` row: 44x44dp golden app icon + bold 15.5sp title (`LinkGuard`) +
 *   12.5sp golden protection/account status line with a 6dp glowing golden dot.
 * - Trailing `.iconbtn` (44x44dp, 15dp radius, frosted glass): notification bell with
 *   optional `#F85149` alert dot.
 */
@Composable
fun GitBuildTopBar(
    statusText: String = "الحماية نشطة · 6 طبقات فحص",
    hasUnreadAlert: Boolean = false,
    onBellClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = LG.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            ShieldBrandMark(size = 44.dp)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "LinkGuard",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = colors.ink,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(colors.goldText),
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = colors.goldText,
                    )
                }
            }
        }

        val btnShape = RoundedCornerShape(15.dp)
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(btnShape)
                .background(colors.softBg)
                .border(1.dp, colors.softBorder, btnShape)
                .clickable(onClick = onBellClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = LgIcons.Bell,
                contentDescription = "الإشعارات",
                tint = colors.ink,
                modifier = Modifier.size(20.dp),
            )
            if (hasUnreadAlert) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 10.dp, top = 10.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Palette.DangerBright)
                        .border(1.5.dp, colors.bg1, CircleShape),
                )
            }
        }
    }
}

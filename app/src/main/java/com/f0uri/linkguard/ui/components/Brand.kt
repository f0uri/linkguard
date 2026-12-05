package com.f0uri.linkguard.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.linkguard.R
import com.f0uri.linkguard.ui.theme.GoldLight
import com.f0uri.linkguard.ui.theme.GoldPrimary
import com.f0uri.linkguard.ui.theme.LinkGuardSans
import com.f0uri.linkguard.ui.theme.LocalLinkGuardPalette

/**
 * The official LinkGuard artwork, displayed 100% uncropped (ContentScale.Fit) inside a
 * golden-bordered frame matching QRMaster's brand icon presentation.
 */
@Composable
fun LinkGuardMark(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    glowing: Boolean = true,
) {
    val shape = RoundedCornerShape(size * 0.26f)
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = if (glowing) 14.dp else 6.dp,
                shape = shape,
                ambientColor = GoldPrimary.copy(alpha = 0.45f),
                spotColor = GoldLight.copy(alpha = 0.55f),
            )
            .clip(shape)
            .background(Color.White)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(GoldLight.copy(alpha = 0.85f), GoldPrimary.copy(alpha = 0.55f)),
                ),
                shape = shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.linkguard_logo),
            contentDescription = "شعار LinkGuard",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/** Persistent QRMaster-style top app bar lockup: uncropped icon + gold title + Arabic subtitle. */
@Composable
fun BrandHeader(
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val palette = LocalLinkGuardPalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LinkGuardMark(size = 48.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
            Text(
                text = "LinkGuard",
                fontFamily = LinkGuardSans,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = palette.goldText,
                letterSpacing = (-0.2).sp,
            )
            Text(
                text = "فاحص الروابط والحماية من التصيّد · Scan. Detect. Stay Safe.",
                fontFamily = LinkGuardSans,
                fontWeight = FontWeight.Normal,
                fontSize = 11.5.sp,
                color = palette.inkSecondary,
                maxLines = 1,
            )
        }
        trailing?.invoke()
    }
}

/** Section heading with an optional subtitle and a trailing action. */
@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val palette = LocalLinkGuardPalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = LinkGuardSans,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = palette.ink,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontFamily = LinkGuardSans,
                    fontSize = 12.sp,
                    color = palette.inkSecondary,
                )
            }
        }
        trailing?.invoke()
    }
}

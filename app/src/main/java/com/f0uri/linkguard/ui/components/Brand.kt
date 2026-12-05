package com.f0uri.linkguard.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.linkguard.R
import com.f0uri.linkguard.ui.theme.EmeraldNeon
import com.f0uri.linkguard.ui.theme.IceBlue
import com.f0uri.linkguard.ui.theme.LinkGuardSans
import com.f0uri.linkguard.ui.theme.TextSecondary

/**
 * The official LinkGuard mark, drawn from the shipped artwork. It is framed with a
 * neon ring so the square glyph reads as a premium app icon inside the UI.
 */
@Composable
fun LinkGuardMark(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    glowing: Boolean = true,
) {
    val shape = RoundedCornerShape(size * 0.26f)
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = if (glowing) 22.dp else 6.dp,
                shape = shape,
                ambientColor = EmeraldNeon.copy(alpha = 0.55f),
                spotColor = EmeraldNeon.copy(alpha = 0.7f),
            )
            .clip(shape)
            .background(Color(0xFF060B18))
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    listOf(EmeraldNeon.copy(alpha = 0.9f), IceBlue.copy(alpha = 0.65f)),
                ),
                shape = shape,
            )
            .padding(2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.linkguard_logo),
            contentDescription = "شعار LinkGuard",
            modifier = Modifier
                .size(size - 4.dp)
                .clip(RoundedCornerShape(size * 0.24f)),
        )
    }
}

/** Wordmark + tagline lockup used at the top of every main screen. */
@Composable
fun BrandHeader(
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LinkGuardMark(size = 58.dp)
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
            Text(
                text = "LinkGuard",
                fontFamily = LinkGuardSans,
                fontWeight = FontWeight.Bold,
                fontSize = 27.sp,
                color = Color.White,
                letterSpacing = 0.4.sp,
            )
            Text(
                text = "Scan. Detect. Stay Safe.",
                fontFamily = LinkGuardSans,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                letterSpacing = 1.5.sp,
                color = EmeraldNeon.copy(alpha = 0.92f),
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
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = LinkGuardSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
                color = Color.White,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontFamily = LinkGuardSans,
                    fontSize = 12.sp,
                    color = TextSecondary,
                )
            }
        }
        trailing?.invoke()
    }
}

package com.f0uri.linkguard.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.f0uri.linkguard.BuildConfig
import com.f0uri.linkguard.data.AppSettings
import com.f0uri.linkguard.data.UpdateState
import com.f0uri.linkguard.ui.components.GlassActionButton
import com.f0uri.linkguard.ui.components.GlassCard
import com.f0uri.linkguard.ui.components.HairlineDivider
import com.f0uri.linkguard.ui.components.LgIcons
import com.f0uri.linkguard.ui.components.LinkGuardMark
import com.f0uri.linkguard.ui.components.NeonScanButton
import com.f0uri.linkguard.ui.components.ScreenHeader
import com.f0uri.linkguard.ui.theme.CriticalRed
import com.f0uri.linkguard.ui.theme.GoldActionBrush
import com.f0uri.linkguard.ui.theme.GoldInk
import com.f0uri.linkguard.ui.theme.GoldLight
import com.f0uri.linkguard.ui.theme.GoldPrimary
import com.f0uri.linkguard.ui.theme.LocalLinkGuardPalette
import com.f0uri.linkguard.ui.theme.SafeGreen

/** Privacy switches, browser protection, dark theme, and the OTA update card — styled in QRMaster's golden glass. */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    updateState: UpdateState,
    onBack: () -> Unit,
    onNetworkChange: (Boolean) -> Unit,
    onExternalChange: (Boolean) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    onBrowserGuardChange: (Boolean) -> Unit,
    onGuardOnlyDangerousChange: (Boolean) -> Unit,
    onCheckUpdate: () -> Unit,
    onDownloadUpdate: (UpdateState.Available) -> Unit,
    onInstallUpdate: (String) -> Unit,
    onOpenInstallPermission: () -> Unit,
    onDismissUpdate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLinkGuardPalette.current
    var showExternalConsent by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ScreenHeader(
                title = "الإعدادات",
                subtitle = "تخصيص الأمان والخصوصية والمظهر والتحديثات",
            )
        }

        item {
            UpdateCard(
                state = updateState,
                onCheck = onCheckUpdate,
                onDownload = onDownloadUpdate,
                onInstall = onInstallUpdate,
                onPermission = onOpenInstallPermission,
                onDismiss = onDismissUpdate,
            )
        }

        item { GroupLabel("الأمان والخصوصية", LgIcons.Shield) }

        item {
            SettingsCard {
                SettingRow(
                    icon = LgIcons.Bolt,
                    title = "الفحص الشبكي",
                    description = "تتبع إعادة التوجيه وفحص شهادة SSL وسمعة الموقع. يفتح اتصالًا بالموقع نفسه فقط، دون وسيط.",
                    checked = settings.allowNetwork,
                    onCheckedChange = onNetworkChange,
                )
                HairlineDivider(modifier = Modifier.fillMaxWidth())
                SettingRow(
                    icon = LgIcons.Globe,
                    title = "خدمات السمعة الخارجية",
                    description = "إرسال الرابط إلى خدمة سمعة خارجية. معطّل افتراضيًا ولا يعمل إلا بموافقتك الصريحة.",
                    checked = settings.allowExternalReputation,
                    onCheckedChange = { enabled ->
                        if (enabled) showExternalConsent = true else onExternalChange(false)
                    },
                )
                HairlineDivider(modifier = Modifier.fillMaxWidth())
                SettingRow(
                    icon = LgIcons.Radar,
                    title = "حماية التصفح",
                    description = "فحص الروابط قبل فتحها من التطبيقات الأخرى، وعرض تحذير عند الاشتباه.",
                    checked = settings.browserGuard,
                    onCheckedChange = onBrowserGuardChange,
                )
                AnimatedVisibility(visible = settings.browserGuard) {
                    Column {
                        HairlineDivider(modifier = Modifier.fillMaxWidth())
                        SettingRow(
                            icon = LgIcons.Warning,
                            title = "تحذير للروابط الخطرة فقط",
                            description = "إظهار شاشة التحذير عند الخطورة العالية أو الحرجة فقط، دون مقاطعة الروابط المتوسطة.",
                            checked = settings.guardWarnOnlyDangerous,
                            onCheckedChange = onGuardOnlyDangerousChange,
                        )
                    }
                }
            }
        }

        item { GroupLabel("المظهر", LgIcons.Moon) }

        item {
            SettingsCard {
                SettingRow(
                    icon = LgIcons.Moon,
                    title = "الوضع الداكن",
                    description = if (settings.darkTheme) "مفعّل — خلفية داكنة فاخرة مع لمسات ذهبية" else "معطّل — مظهر فاتح دافئ مع لمسات ذهبية",
                    checked = settings.darkTheme,
                    onCheckedChange = onDarkThemeChange,
                )
            }
        }

        item { GroupLabel("عن التطبيق", LgIcons.Lock) }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(18.dp)) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LinkGuardMark(size = 50.dp, glowing = false)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "LinkGuard Premium",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.goldText,
                            )
                            Text(
                                text = "الإصدار ${BuildConfig.VERSION_NAME} · Scan. Detect. Stay Safe.",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.inkSecondary,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    HairlineDivider(modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "فحص الروابط محليًا بست طبقات: تحليل الرابط، فحص النطاق، كشف التصيّد، فحص إعادة التوجيه، فحص SSL، وفحص السمعة. لا حسابات، ولا تتبع، ولا تحليلات. السجل يبقى في قاعدة بيانات محلية على هذا الجهاز.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "تنبيه أمني: HTTPS وحده ليس دليل أمان، وغياب التحذيرات ليس دليل أمان قاطعًا.",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.goldText,
                    )
                }
            }
        }
    }

    if (showExternalConsent) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showExternalConsent = false }) {
            GlassCard(padding = PaddingValues(22.dp), glow = GoldPrimary, glowAlpha = 0.22f) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = LgIcons.Globe,
                        contentDescription = null,
                        tint = palette.goldIcon,
                        modifier = Modifier.size(30.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "موافقة على مشاركة الرابط",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.ink,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "عند تفعيل هذا الخيار سيُرسل الرابط الذي تفحصه إلى خدمة سمعة خارجية للتحقق من سمعته. لا تفعّله إن كنت تفحص روابط خاصة أو حساسة أو تحتوي بياناتك.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassActionButton(
                            text = "إلغاء",
                            accent = palette.inkSecondary,
                            modifier = Modifier.weight(1f),
                            onClick = { showExternalConsent = false },
                        )
                        GlassActionButton(
                            text = "أوافق",
                            accent = GoldLight,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                showExternalConsent = false
                                onExternalChange(true)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateCard(
    state: UpdateState,
    onCheck: () -> Unit,
    onDownload: (UpdateState.Available) -> Unit,
    onInstall: (String) -> Unit,
    onPermission: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalLinkGuardPalette.current
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        glow = if (state is UpdateState.Available) GoldPrimary else null,
        glowAlpha = 0.18f,
        padding = PaddingValues(18.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(GoldPrimary.copy(alpha = 0.14f))
                        .border(1.dp, GoldPrimary.copy(alpha = 0.34f), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = LgIcons.Download,
                        contentDescription = null,
                        tint = palette.goldIcon,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "التحديثات الفورية (OTA)",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.ink,
                    )
                    Text(
                        text = "الإصدار الحالي ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkTertiary,
                        fontFamily = FontFamily.Monospace,
                    )
                }
                GlassActionButton(
                    text = when (state) {
                        UpdateState.Checking -> "…"
                        else -> "تحقق"
                    },
                    icon = LgIcons.Radar,
                    height = 38.dp,
                    enabled = state !is UpdateState.Checking && state !is UpdateState.Downloading,
                    onClick = onCheck,
                )
            }

            Spacer(Modifier.height(12.dp))
            HairlineDivider(modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))

            when (state) {
                is UpdateState.Idle -> Text(
                    text = "تحقّق من توفر إصدار جديد وتنزيله وتثبيته مباشرة من داخل التطبيق.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary,
                )
                is UpdateState.Checking -> Text(
                    text = "جارٍ التحقق من آخر إصدار…",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.goldText,
                )
                is UpdateState.UpToDate -> Text(
                    text = "أنت تستخدم أحدث إصدار متاح.",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = SafeGreen,
                )
                is UpdateState.Available -> Column {
                    Text(
                        text = "يتوفر إصدار جديد ${state.versionName}",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.goldText,
                    )
                    if (state.notes.isNotBlank()) {
                        Text(
                            text = state.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    NeonScanButton(
                        text = "تنزيل وتثبيت التحديث",
                        icon = LgIcons.Download,
                        onClick = { onDownload(state) },
                    )
                }
                is UpdateState.Downloading -> Column {
                    Text(
                        text = "جارٍ تنزيل التحديث… ${state.progress}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.goldText,
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(palette.track),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(state.progress / 100f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(GoldActionBrush),
                        )
                    }
                }
                is UpdateState.ReadyToInstall -> NeonScanButton(
                    text = "تثبيت التحديث الآن",
                    icon = LgIcons.Check,
                    onClick = { onInstall(state.apkPath) },
                )
                is UpdateState.NeedsInstallPermission -> Column {
                    Text(
                        text = "يلزم السماح بتثبيت التطبيقات من هذا المصدر لإكمال التحديث.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.goldText,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassActionButton(
                            text = "فتح الإعدادات",
                            accent = GoldLight,
                            modifier = Modifier.weight(1f),
                            onClick = onPermission,
                        )
                        GlassActionButton(
                            text = "تثبيت",
                            accent = SafeGreen,
                            modifier = Modifier.weight(1f),
                            onClick = { onInstall(state.apkPath) },
                        )
                    }
                }
                is UpdateState.Failed -> Column {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = CriticalRed,
                    )
                    Spacer(Modifier.height(8.dp))
                    GlassActionButton(
                        text = "إغلاق",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onDismiss,
                    )
                }
            }
        }
    }
}

@Composable
private fun GroupLabel(text: String, icon: ImageVector) {
    val palette = LocalLinkGuardPalette.current
    Row(
        modifier = Modifier.padding(top = 4.dp, start = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = palette.goldIcon, modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(7.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = palette.goldText,
        )
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        padding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Column { content() }
    }
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val palette = LocalLinkGuardPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(GoldPrimary.copy(alpha = if (checked) 0.16f else 0.08f))
                .border(
                    1.dp,
                    GoldPrimary.copy(alpha = if (checked) 0.36f else 0.18f),
                    RoundedCornerShape(13.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) palette.goldIcon else palette.inkTertiary,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.ink,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkSecondary,
            )
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = GoldPrimary,
                checkedBorderColor = GoldLight,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = palette.track,
                uncheckedBorderColor = GoldPrimary.copy(alpha = 0.28f),
            ),
        )
    }
}

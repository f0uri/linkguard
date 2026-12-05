package com.f0uri.linkguard.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.f0uri.linkguard.BuildConfig
import com.f0uri.linkguard.data.AppSettings
import com.f0uri.linkguard.data.UpdateState
import com.f0uri.linkguard.ui.components.GhostButton
import com.f0uri.linkguard.ui.components.GitBuildBadgeTone
import com.f0uri.linkguard.ui.components.GitBuildRow
import com.f0uri.linkguard.ui.components.GitBuildRowIcon
import com.f0uri.linkguard.ui.components.GitBuildSectionHeader
import com.f0uri.linkguard.ui.components.GitBuildStatusBadge
import com.f0uri.linkguard.ui.components.GitBuildSwitch
import com.f0uri.linkguard.ui.components.GlassCard
import com.f0uri.linkguard.ui.components.GlassSoftCard
import com.f0uri.linkguard.ui.components.LgIcons
import com.f0uri.linkguard.ui.components.NeonButton
import com.f0uri.linkguard.ui.components.ShieldBrandMark
import com.f0uri.linkguard.ui.theme.LG
import com.f0uri.linkguard.ui.theme.LinkGuardMono
import com.f0uri.linkguard.ui.theme.Palette

@Composable
fun SettingsScreen(
    settings: AppSettings,
    otaState: UpdateState,
    contentPadding: PaddingValues,
    onToggleNetwork: (Boolean) -> Unit,
    onToggleOnlineReputation: (Boolean) -> Unit,
    onToggleExternal: (Boolean) -> Unit,
    onUpdateSafeBrowsingKey: (String) -> Unit,
    onToggleDark: (Boolean) -> Unit,
    onToggleGuard: (Boolean) -> Unit,
    onToggleGuardOnlyDangerous: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: (UpdateState.Available) -> Unit,
    onInstallUpdate: (String) -> Unit,
) {
    val colors = LG.colors
    val context = LocalContext.current
    val scroll = rememberScrollState()
    var confirmFullUrlConsent by remember { mutableStateOf(false) }
    var confirmDirectConsent by remember { mutableStateOf(false) }
    var editGsbKeyDialog by remember { mutableStateOf(false) }
    var gsbDraft by remember(settings.safeBrowsingApiKey) { mutableStateOf(settings.safeBrowsingApiKey) }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(contentPadding)
            .padding(horizontal = 18.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Section 1 — Online Reputation & Privacy (exact GitBuild `.sec-title` + `.glass` grouped rows)
        GitBuildSectionHeader(
            title = "فحص السمعة والخصوصية",
            note = "بدون مفاتيح مدمجة · خصوصية كاملة",
        )
        GlassCard(
            shape = RoundedCornerShape(22.dp),
            padding = PaddingValues(vertical = 2.dp),
        ) {
            Column {
                GitBuildRow(
                    icon = LgIcons.Shield,
                    title = "فحص السمعة عبر الإنترنت",
                    subtitle = "يتحقق من قوائم URLhaus والتصيّد المحدّثة وبصمات التجزئة دون إرسال الرابط الكامل لأي خدمة خارجية.",
                    goldenIcon = true,
                    showDivider = true,
                    trailing = {
                        GitBuildSwitch(
                            checked = settings.allowOnlineReputation,
                            onCheckedChange = onToggleOnlineReputation,
                        )
                    },
                )
                GitBuildRow(
                    icon = LgIcons.Globe,
                    title = "الاتصال المباشر بالرابط أثناء الفحص",
                    subtitle = "إرسال الرابط الكامل للموقع المستهدف وتتبع التحويلات؛ يتطلب موافقتك الصريحة.",
                    goldenIcon = true,
                    showDivider = true,
                    trailing = {
                        GitBuildSwitch(
                            checked = settings.allowNetwork,
                            onCheckedChange = { if (it) confirmDirectConsent = true else onToggleNetwork(false) },
                        )
                    },
                )
                GitBuildRow(
                    icon = LgIcons.Key,
                    title = "مفتاح Google Safe Browsing (اختياري)",
                    subtitle = if (settings.safeBrowsingApiKey.isBlank()) {
                        "غير مضاف — يعمل المحرك المحلي وقوائم URLhaus بدونه، وعند إضافته يُرسل بادئة تجزئة 4 بايت فقط."
                    } else {
                        "مضاف على جهازك — يُرسل بادئة تجزئة SHA-256 من 4 بايت فقط دون كشف الرابط."
                    },
                    goldenIcon = settings.safeBrowsingApiKey.isNotBlank(),
                    showDivider = true,
                    onClick = {
                        gsbDraft = settings.safeBrowsingApiKey
                        editGsbKeyDialog = true
                    },
                    trailing = {
                        GitBuildStatusBadge(
                            label = if (settings.safeBrowsingApiKey.isBlank()) "إضافة" else "مفعّل",
                            tone = if (settings.safeBrowsingApiKey.isBlank()) GitBuildBadgeTone.NEUTRAL else GitBuildBadgeTone.GOLD,
                        )
                    },
                )
                GitBuildRow(
                    icon = LgIcons.Globe,
                    title = "إرسال الرابط الكامل لفحص URLhaus المباشر",
                    subtitle = "معطّل افتراضيًا — لا يُرسل أي رابط كامل لخدمة خارجية إلا بموافقتك الصريحة هنا.",
                    goldenIcon = settings.allowExternalReputation,
                    showDivider = false,
                    trailing = {
                        GitBuildSwitch(
                            checked = settings.allowExternalReputation,
                            onCheckedChange = { want ->
                                if (want) confirmFullUrlConsent = true else onToggleExternal(false)
                            },
                        )
                    },
                )
            }
        }

        // Section 2 — Browser Guard
        GitBuildSectionHeader(
            title = "درع المتصفح التلقائي",
            note = "فحص الروابط المفتوحة باستخدام LinkGuard",
        )
        GlassCard(
            shape = RoundedCornerShape(22.dp),
            padding = PaddingValues(vertical = 2.dp),
        ) {
            Column {
                GitBuildRow(
                    icon = LgIcons.Shield,
                    title = "تفعيل درع المتصفح",
                    subtitle = "يفحص الروابط التي تضغط عليها في واتساب وتيليجرام والرسائل قبل فتح المتصفح.",
                    goldenIcon = true,
                    showDivider = true,
                    trailing = {
                        GitBuildSwitch(
                            checked = settings.browserGuard,
                            onCheckedChange = { enabled ->
                                onToggleGuard(enabled)
                            },
                        )
                    },
                )
                GitBuildRow(
                    icon = LgIcons.Radar,
                    title = "اعتراض الروابط الخطيرة فقط",
                    subtitle = "يمرّر الروابط السليمة فورًا إلى متصفحك، ويوقفك فقط عند اكتشاف خطر.",
                    goldenIcon = settings.browserGuard,
                    showDivider = true,
                    trailing = {
                        GitBuildSwitch(
                            checked = settings.guardWarnOnlyDangerous,
                            enabled = settings.browserGuard,
                            onCheckedChange = onToggleGuardOnlyDangerous,
                        )
                    },
                )

            }
        }

        // Section 3 — Appearance
        GitBuildSectionHeader(
            title = "المظهر والعرض",
            note = "تصميم زجاجي ذهبي",
        )
        GlassCard(
            shape = RoundedCornerShape(22.dp),
            padding = PaddingValues(vertical = 2.dp),
        ) {
            GitBuildRow(
                icon = LgIcons.Moon,
                title = "المظهر الداكن",
                subtitle = if (settings.darkTheme) "مفعّل — خلفية داكنة (#0D1117) بلمسات ذهبية" else "معطّل — مظهر فاتح دافئ (#F7F5F0)",
                goldenIcon = true,
                showDivider = false,
                trailing = {
                    GitBuildSwitch(
                        checked = settings.darkTheme,
                        onCheckedChange = onToggleDark,
                    )
                },
            )
        }

        // Section 4 — OTA Updates
        GitBuildSectionHeader(
            title = "التحديثات والإصدار",
            note = "الإصدار الحالي v${BuildConfig.VERSION_NAME}",
        )
        UpdateCard(
            state = otaState,
            onCheck = onCheckUpdates,
            onDownload = onDownloadUpdate,
            onInstall = onInstallUpdate,
        )

        // Section 5 — About card (GitBuild `.appcard`)
        GlassCard(
            shape = RoundedCornerShape(22.dp),
            padding = PaddingValues(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ShieldBrandMark(size = 54.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "LinkGuard",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = colors.ink,
                    )
                    Text(
                        text = "com.f0uri.linkguard · v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = LinkGuardMono,
                            fontSize = 12.sp,
                            textDirection = TextDirection.Ltr,
                        ),
                        color = colors.inkSubtle,
                    )
                    Text(
                        text = "6 طبقات فحص أمنية · بدون تتبع أو إعلانات",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = colors.goldText,
                    )
                }
                GitBuildStatusBadge(
                    label = "محمي",
                    tone = GitBuildBadgeTone.GOLD,
                )
            }
        }

        Spacer(Modifier.height(8.dp))
    }

    if (confirmDirectConsent) {
        AlertDialog(
            onDismissRequest = { confirmDirectConsent = false },
            containerColor = colors.bg2,
            title = { Text("السماح بالاتصال المباشر بالرابط؟", color = colors.ink) },
            text = { Text("سيُرسل الرابط الكامل إلى الموقع الذي تفحصه وإلى أي وجهة يُعاد التوجيه إليها. قد يحتوي الرابط على بيانات حساسة. يمكن إيقاف هذا الخيار في أي وقت، ويعمل الفحص المحلي وقوائم السمعة بدونه.", color = colors.inkSubtle) },
            confirmButton = { TextButton(onClick = { confirmDirectConsent = false; onToggleNetwork(true) }) { Text("أوافق", color = colors.goldText) } },
            dismissButton = { TextButton(onClick = { confirmDirectConsent = false }) { Text("إلغاء", color = colors.inkSubtle) } },
        )
    }

    if (confirmFullUrlConsent) {
        AlertDialog(
            onDismissRequest = { confirmFullUrlConsent = false },
            containerColor = colors.bg2,
            titleContentColor = colors.ink,
            textContentColor = colors.inkSubtle,
            title = { Text("موافقة صريحة على مشاركة الرابط الكامل") },
            text = {
                Text(
                    "ملاحظة مهمّة: ميزة «فحص السمعة عبر الإنترنت» تعمل أصلًا بدون إرسال الرابط الكامل (عبر قوائم التهديدات وبصمات التجزئة).\n\n" +
                        "تفعيل هذا الخيار الإضافي يسمح بإرسال نص الرابط الكامل مباشرةً إلى واجهة URLhaus العامة للتحقق من المسار الكامل. لا تفعّله إذا كنت تفحص روابط خاصة أو سرية.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmFullUrlConsent = false
                    onToggleExternal(true)
                }) {
                    Text("أوافق على إرسال الرابط", color = colors.goldText)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmFullUrlConsent = false }) {
                    Text("إلغاء", color = colors.inkSubtle)
                }
            },
        )
    }

    if (editGsbKeyDialog) {
        AlertDialog(
            onDismissRequest = { editGsbKeyDialog = false },
            containerColor = colors.bg2,
            titleContentColor = colors.ink,
            textContentColor = colors.inkSubtle,
            title = { Text("مفتاح Google Safe Browsing (اختياري)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "لا يتضمن الكود أي مفتاح مدمج. يمكنك إدخال مفتاحك الشخصي اختياريًا لتفعيل استعلام بصمات التجزئة (4-byte SHA-256 hash-prefix) دون كشف الرابط، أو تركه فارغًا للاعتماد على قوائم URLhaus والمحرك المحلي.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.softBg)
                            .border(1.dp, colors.softBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                    ) {
                        if (gsbDraft.isEmpty()) {
                            Text(
                                text = "أدخل مفتاح API اختياري أو اتركه فارغًا…",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = LinkGuardMono),
                                color = colors.inkMuted,
                            )
                        }
                        BasicTextField(
                            value = gsbDraft,
                            onValueChange = { gsbDraft = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = colors.ink,
                                fontFamily = LinkGuardMono,
                                textDirection = TextDirection.Ltr,
                            ),
                            cursorBrush = SolidColor(Palette.Gold),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateSafeBrowsingKey(gsbDraft.trim())
                    editGsbKeyDialog = false
                }) {
                    Text("حفظ على جهازي", color = colors.goldText)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    gsbDraft = ""
                    onUpdateSafeBrowsingKey("")
                    editGsbKeyDialog = false
                }) {
                    Text("مسح المفتاح", color = Palette.DangerBright)
                }
            },
        )
    }
}

@Composable
private fun UpdateCard(
    state: UpdateState,
    onCheck: () -> Unit,
    onDownload: (UpdateState.Available) -> Unit,
    onInstall: (String) -> Unit,
) {
    val colors = LG.colors
    val context = LocalContext.current

    GlassCard(
        shape = RoundedCornerShape(22.dp),
        padding = PaddingValues(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GitBuildRowIcon(icon = LgIcons.Download, golden = true)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "التحقق من إصدار جديد عبر GitHub",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.ink,
                    )
                    Text(
                        text = "الإصدار المثبّت: v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = LinkGuardMono,
                            fontSize = 12.sp,
                        ),
                        color = colors.inkSubtle,
                    )
                }
                GitBuildStatusBadge(
                    label = "OTA",
                    tone = GitBuildBadgeTone.GOLD,
                )
            }

            when (state) {
                UpdateState.Idle -> {
                    GhostButton(
                        text = "فحص وجود تحديث الآن",
                        goldenTint = true,
                        onClick = onCheck,
                        leading = {
                            Icon(
                                imageVector = LgIcons.Download,
                                contentDescription = null,
                                tint = colors.goldText,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                UpdateState.Checking -> {
                    Text("جارٍ التحقق من أحدث إصدار على GitHub…", style = MaterialTheme.typography.bodySmall, color = colors.inkSubtle)
                    LinearProgressIndicator(
                        color = Palette.GoldLight,
                        trackColor = colors.track,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                UpdateState.UpToDate -> {
                    Text(
                        text = "أنت على أحدث إصدار متوفر (${BuildConfig.VERSION_NAME}).",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (colors.isDark) Palette.Safe else Palette.SafeDeep,
                    )
                    GhostButton(text = "إعادة التحقق", onClick = onCheck, modifier = Modifier.fillMaxWidth())
                }
                is UpdateState.Available -> {
                    GlassSoftCard(shape = RoundedCornerShape(14.dp), padding = PaddingValues(12.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "يتوفر الإصدار v${state.versionName}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.goldText,
                            )
                            if (state.notes.isNotBlank()) {
                                Text(
                                    text = state.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkSubtle,
                                )
                            }
                        }
                    }
                    NeonButton(
                        text = "تنزيل التحديث وتثبيته",
                        onClick = { onDownload(state) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                is UpdateState.Downloading -> {
                    Text("جارٍ تنزيل حزمة التحديث… ${state.progress}%", style = MaterialTheme.typography.bodySmall, color = colors.inkSubtle)
                    LinearProgressIndicator(
                        progress = { (state.progress / 100f).coerceIn(0f, 1f) },
                        color = Palette.GoldLight,
                        trackColor = colors.track,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                is UpdateState.ReadyToInstall -> {
                    val canInstall = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        context.packageManager.canRequestPackageInstalls()
                    } else true
                    if (!canInstall) {
                        NeonButton(
                            text = "منح إذن تثبيت التحديث",
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    val i = Intent(
                                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                        Uri.parse("package:${context.packageName}"),
                                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    runCatching { context.startActivity(i) }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        NeonButton(
                            text = "تثبيت التحديث الآن",
                            onClick = { onInstall(state.apkPath) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                is UpdateState.NeedsInstallPermission -> {
                    NeonButton(
                        text = "منح إذن تثبيت التحديث",
                        onClick = {
                            val i = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            runCatching { context.startActivity(i) }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                is UpdateState.Failed -> {
                    Text(state.message, style = MaterialTheme.typography.bodySmall, color = Palette.DangerBright)
                    GhostButton(text = "إعادة المحاولة", onClick = onCheck, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

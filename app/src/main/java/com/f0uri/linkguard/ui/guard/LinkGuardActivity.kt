package com.f0uri.linkguard.ui.guard

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.f0uri.linkguard.LinkGuardApp
import com.f0uri.linkguard.engine.ScanOptions
import com.f0uri.linkguard.engine.model.ScanEvent
import com.f0uri.linkguard.engine.model.ScanReport
import com.f0uri.linkguard.engine.protection.BrowserGuard
import com.f0uri.linkguard.ui.components.GlassActionButton
import com.f0uri.linkguard.ui.components.GlassCard
import com.f0uri.linkguard.ui.components.GlassPill
import com.f0uri.linkguard.ui.components.HairlineDivider
import com.f0uri.linkguard.ui.components.LgIcons
import com.f0uri.linkguard.ui.components.LinkGuardMark
import com.f0uri.linkguard.ui.components.MidnightBackdrop
import com.f0uri.linkguard.ui.components.NeonScanButton
import com.f0uri.linkguard.ui.theme.CriticalRed
import com.f0uri.linkguard.ui.theme.GoldLight
import com.f0uri.linkguard.ui.theme.GoldPrimary
import com.f0uri.linkguard.ui.theme.LinkGuardTheme
import com.f0uri.linkguard.ui.theme.LocalLinkGuardPalette
import com.f0uri.linkguard.ui.theme.SafeGreen
import com.f0uri.linkguard.ui.theme.color
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Pre-open protection screen. Other apps (or the LinkGuard bridge) send the link here
 * before it reaches a browser; the engine scores it and the user decides.
 */
class LinkGuardActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val target = intent?.getStringExtra(EXTRA_URL)
            ?: intent?.dataString
        val app = LinkGuardApp.from(this)
        setContent {
            val prefs by app.settings.settings.collectAsState()
            LinkGuardTheme(darkTheme = prefs.darkTheme) {
                MidnightBackdrop {
                    GuardScreen(
                        url = target.orEmpty(),
                        onOpen = { openInBrowser(it) },
                        onClose = { finish() },
                    )
                }
            }
        }
    }

    private fun openInBrowser(url: String) {
        val normalized = if (url.startsWith("http")) url else "https://$url"
        runCatching {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalized)))
        }
        finish()
    }

    companion object {
        const val EXTRA_URL = "extra_url"
    }
}

@Composable
private fun GuardScreen(
    url: String,
    onOpen: (String) -> Unit,
    onClose: () -> Unit,
) {
    val palette = LocalLinkGuardPalette.current
    var report by remember { mutableStateOf<ScanReport?>(null) }
    var failed by remember { mutableStateOf(false) }

    LaunchedEffect(url) {
        if (url.isBlank()) {
            failed = true
            return@LaunchedEffect
        }
        val app = LinkGuardApp.instance
        val prefs = app.settings.settings.value
        val engine = app.engineFor(prefs.allowNetwork)
        withContext(Dispatchers.Default) {
            var completed: ScanReport? = null
            engine.scan(
                url,
                ScanOptions(allowNetwork = prefs.allowNetwork, allowExternalReputation = false),
            ).collect { event ->
                if (event is ScanEvent.Completed) completed = event.report
            }
            report = completed ?: BrowserGuard.fallbackReport(url, prefs.allowNetwork)
            completed?.let { app.history.save(it) }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().padding(22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinkGuardMark(size = 42.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "LinkGuard",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.goldText,
                    )
                    Text(
                        text = "حماية التصفح قبل الفتح",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.inkSecondary,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                glow = when {
                    report?.riskLevel?.isDangerous == true -> CriticalRed
                    report != null -> GoldPrimary
                    else -> null
                },
                glowAlpha = 0.25f,
                padding = PaddingValues(22.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val current = report
                    when {
                        current == null && !failed -> {
                            CircularProgressIndicator(
                                color = palette.goldIcon,
                                strokeWidth = 2.4.dp,
                                modifier = Modifier.size(34.dp),
                            )
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "جارٍ فحص الرابط قبل فتحه…",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.ink,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "طبقات تحليل الرابط والنطاق وكشف التصيّد تعمل الآن على جهازك.",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.inkSecondary,
                                textAlign = TextAlign.Center,
                            )
                        }
                        current == null -> {
                            Icon(LgIcons.Warning, null, tint = GoldLight, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "لم يصل رابط صالح",
                                style = MaterialTheme.typography.headlineSmall,
                                color = palette.ink,
                            )
                            Spacer(Modifier.height(16.dp))
                            GlassActionButton(text = "إغلاق", modifier = Modifier.fillMaxWidth(), onClick = onClose)
                        }
                        else -> {
                            val accent = if (current.riskLevel.isDangerous) CriticalRed else SafeGreen
                            Icon(
                                imageVector = if (current.riskLevel.isDangerous) LgIcons.Block else LgIcons.ShieldCheck,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(36.dp),
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (current.riskLevel.isDangerous) "تحذير: رابط مشبوه" else current.verdict,
                                style = MaterialTheme.typography.headlineSmall,
                                color = accent,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = current.domainInfo.displayDomain.ifBlank { current.url },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = FontFamily.Monospace,
                                    textDirection = TextDirection.Ltr,
                                ),
                                color = palette.inkSecondary,
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GlassPill(color = current.riskLevel.color()) {
                                    Text(
                                        text = "خطورة ${current.riskScore}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = current.riskLevel.color(),
                                    )
                                }
                                GlassPill(color = GoldPrimary) {
                                    Text(
                                        text = "ثقة ${current.confidence}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.goldText,
                                    )
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            HairlineDivider(modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = current.recommendation,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSecondary,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(18.dp))
                            if (current.riskLevel.isDangerous) {
                                NeonScanButton(
                                    text = "إغلاق الرابط وحماية الجهاز",
                                    icon = LgIcons.ShieldCheck,
                                    onClick = onClose,
                                )
                                Spacer(Modifier.height(10.dp))
                                GlassActionButton(
                                    text = "متابعة على مسؤوليتي",
                                    accent = CriticalRed,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { onOpen(current.url) },
                                )
                            } else {
                                NeonScanButton(
                                    text = "فتح الرابط",
                                    icon = LgIcons.Globe,
                                    onClick = { onOpen(current.url) },
                                )
                                Spacer(Modifier.height(10.dp))
                                GlassActionButton(
                                    text = "رجوع",
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = onClose,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "HTTPS وحده ليس دليل أمان، وغياب التحذيرات ليس دليل أمان قاطعًا.",
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkTertiary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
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
import com.f0uri.linkguard.ui.components.LgIcons
import com.f0uri.linkguard.ui.components.MidnightBackdrop
import com.f0uri.linkguard.ui.theme.CriticalRed
import com.f0uri.linkguard.ui.theme.EmeraldNeon
import com.f0uri.linkguard.ui.theme.LinkGuardTheme
import com.f0uri.linkguard.ui.theme.MediumAmber
import com.f0uri.linkguard.ui.theme.TextPrimary
import com.f0uri.linkguard.ui.theme.TextSecondary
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
        setContent {
            LinkGuardTheme {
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
        modifier = Modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            glow = when {
                report?.riskLevel?.isDangerous == true -> CriticalRed
                report != null -> EmeraldNeon
                else -> null
            },
            glowAlpha = 0.25f,
            padding = PaddingValues(24.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val current = report
                when {
                    current == null && !failed -> {
                        CircularProgressIndicator(color = EmeraldNeon, strokeWidth = 2.4.dp, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "جارٍ فحص الرابط قبل فتحه…",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "طبقات تحليل البنية والنطاق والتصيّد تعمل الآن على جهازك.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                    current == null -> {
                        Icon(LgIcons.Warning, null, tint = MediumAmber, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "لم يصل رابط صالح",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary,
                        )
                        Spacer(Modifier.height(16.dp))
                        GlassActionButton(text = "إغلاق", modifier = Modifier.fillMaxWidth(), onClick = onClose)
                    }
                    else -> {
                        val accent = if (current.riskLevel.isDangerous) CriticalRed else EmeraldNeon
                        Icon(
                            imageVector = if (current.riskLevel.isDangerous) LgIcons.Block else LgIcons.ShieldCheck,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(34.dp),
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
                            color = TextSecondary,
                        )
                        Spacer(Modifier.height(14.dp))
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            padding = PaddingValues(12.dp),
                        ) {
                            Column {
                                Text(
                                    text = "مستوى الخطورة ${current.riskLabel()} · الثقة ${current.confidence}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = current.recommendation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GlassActionButton(
                                text = if (current.riskLevel.isDangerous) "إغلاق الرابط" else "فتح الرابط",
                                accent = if (current.riskLevel.isDangerous) EmeraldNeon else EmeraldNeon,
                                modifier = Modifier.weight(1f),
                                onClick = if (current.riskLevel.isDangerous) onClose else ({ onOpen(current.url) }),
                            )
                            if (current.riskLevel.isDangerous) {
                                GlassActionButton(
                                    text = "متابعة رغم التحذير",
                                    accent = CriticalRed,
                                    modifier = Modifier.weight(1.2f),
                                    onClick = { onOpen(current.url) },
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "HTTPS وحده لا يضمن صدق الموقع، وغياب التحذيرات ليس دليلًا قاطعًا على الأمان.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.35f),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

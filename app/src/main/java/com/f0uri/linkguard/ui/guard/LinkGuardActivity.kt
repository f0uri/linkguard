package com.f0uri.linkguard.ui.guard

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.f0uri.linkguard.LinkGuardApp
import com.f0uri.linkguard.engine.ScanOptions
import com.f0uri.linkguard.engine.model.ScanEvent
import com.f0uri.linkguard.engine.model.ScanReport
import com.f0uri.linkguard.ui.components.*
import com.f0uri.linkguard.ui.theme.LG
import com.f0uri.linkguard.ui.theme.LinkGuardTheme
import com.f0uri.linkguard.ui.theme.Palette

class LinkGuardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val target = intent?.getStringExtra(EXTRA_URL) ?: intent?.dataString.orEmpty()
        val app = LinkGuardApp.from(this)
        setContent {
            val settings by app.settings.settings.collectAsState()
            LinkGuardTheme(darkTheme = settings.darkTheme) {
                LinkGuardBackdrop {
                    GuardScreen(target, onOpen = ::openInBrowser, onClose = ::finish)
                }
            }
        }
    }

    private fun openInBrowser(url: String) {
        val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).addCategory(Intent.CATEGORY_BROWSABLE)
        // Avoid recursively resolving the link back to LinkGuard.
        val browsers = packageManager.queryIntentActivities(intent, 0)
            .map { it.activityInfo.packageName }.distinct().filter { it != packageName }
        if (browsers.isNotEmpty()) {
            intent.setPackage(browsers.first())
            runCatching { startActivity(intent) }
        }
        finish()
    }

    companion object { const val EXTRA_URL = "extra_url" }
}

@Composable
private fun GuardScreen(url: String, onOpen: (String) -> Unit, onClose: () -> Unit) {
    val colors = LG.colors
    var report by remember(url) { mutableStateOf<ScanReport?>(null) }
    var failed by remember(url) { mutableStateOf(false) }
    LaunchedEffect(url) {
        if (url.isBlank()) {
            failed = true
        } else {
            val app = LinkGuardApp.instance
            val prefs = app.settings.settings.value
            app.engineFor(prefs.allowNetwork || prefs.allowOnlineReputation).scan(url, ScanOptions(
                allowNetwork = prefs.allowNetwork,
                allowOnlineReputation = prefs.allowOnlineReputation,
                allowExternalReputation = prefs.allowExternalReputation,
            )).collect { event ->
                when (event) {
                    is ScanEvent.Completed -> {
                        report = event.report
                        app.history.save(event.report)
                        if (prefs.guardWarnOnlyDangerous && !event.report.riskLevel.isDangerous) onOpen(event.report.url)
                    }
                    is ScanEvent.Failed -> failed = true
                    else -> Unit
                }
            }
        }
    }
    Box(Modifier.fillMaxSize().padding(22.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ShieldBrandMark(size = 48.dp)
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val current = report
                    when {
                        current == null && !failed -> {
                            CircularProgressIndicator(color = colors.goldText)
                            Text("جارٍ فحص الرابط قبل فتحه…", color = colors.ink)
                        }
                        current == null -> {
                            Text("تعذّر إكمال الفحص", color = colors.ink)
                            GhostButton("إغلاق", onClose, modifier = Modifier.fillMaxWidth())
                        }
                        else -> {
                            RiskGauge(current.riskScore, current.riskLevel, size = 96.dp)
                            Text(current.verdict, style = MaterialTheme.typography.titleLarge, color = if (current.riskLevel.isDangerous) Palette.DangerBright else colors.goldText)
                            Text(current.domainInfo.displayDomain.ifBlank { current.url }, color = colors.ink)
                            Text(current.recommendation, color = colors.inkSubtle, textAlign = TextAlign.Center)
                            if (current.riskLevel.isDangerous) {
                                NeonButton("إغلاق الرابط وحماية الجهاز", onClose, modifier = Modifier.fillMaxWidth())
                                GhostButton("متابعة على مسؤوليتي", { onOpen(current.url) }, modifier = Modifier.fillMaxWidth())
                            } else {
                                NeonButton("فتح الرابط", { onOpen(current.url) }, modifier = Modifier.fillMaxWidth())
                                GhostButton("رجوع", onClose, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
            }
            Text("HTTPS وحده ليس دليل أمان، وغياب التحذيرات ليس دليل أمان قاطعًا.", color = colors.inkSubtle, textAlign = TextAlign.Center)
        }
    }
}

package com.f0uri.linkguard

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.f0uri.linkguard.ui.guard.LinkGuardActivity
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.f0uri.linkguard.data.UrlIntake
import com.f0uri.linkguard.ui.ScanViewModel
import com.f0uri.linkguard.ui.components.FloatingShell
import com.f0uri.linkguard.ui.components.GitBuildTopBar
import com.f0uri.linkguard.ui.components.LgIcons
import com.f0uri.linkguard.ui.components.NavTab
import com.f0uri.linkguard.ui.history.HistoryScreen
import com.f0uri.linkguard.ui.home.HomeScreen
import com.f0uri.linkguard.ui.report.ReportScreen
import com.f0uri.linkguard.ui.settings.SettingsScreen
import com.f0uri.linkguard.ui.theme.LG
import com.f0uri.linkguard.ui.theme.LinkGuardTheme

private object Tabs {
    const val HOME = "home"
    const val REPORT = "report"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
}

class MainActivity : ComponentActivity() {

    private val viewModel: ScanViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        handleIncoming(intent)

        setContent {
            val settings by viewModel.settings.collectAsState()
            val scanState by viewModel.state.collectAsState()
            val history by viewModel.history.collectAsState()
            val ota by viewModel.ota.state.collectAsState()
            val scope = rememberCoroutineScope()

            var selectedTab by rememberSaveable { mutableStateOf(Tabs.HOME) }
            var showNotificationsSheet by remember { mutableStateOf(false) }

            LaunchedEffect(scanState.report?.scannedAt) {
                if (scanState.report != null && !scanState.isScanning) {
                    selectedTab = Tabs.REPORT
                }
            }

            BackHandler(enabled = selectedTab != Tabs.HOME) {
                selectedTab = Tabs.HOME
            }

            LinkGuardTheme(darkTheme = settings.darkTheme) {
                val colors = LG.colors
                val blockedCount = history.count { it.riskLevel.isDangerous }
                val statusLine = when {
                    settings.allowOnlineReputation -> "الحماية نشطة · 6 طبقات فحص"
                    settings.allowNetwork -> "فحص شبكي مباشر · بدون سمعة خارجية"
                    else -> "الوضع المحلي فقط · خصوصية قصوى"
                }

                val tabs = remember(scanState.report, blockedCount) {
                    listOf(
                        NavTab(Tabs.HOME, "الرئيسية", LgIcons.Shield),
                        NavTab(Tabs.REPORT, "التقرير", LgIcons.Report, hasBadge = scanState.report != null),
                        NavTab(Tabs.HISTORY, "السجل", LgIcons.History, hasBadge = blockedCount > 0),
                        NavTab(Tabs.SETTINGS, "الإعدادات", LgIcons.Settings),
                    )
                }

                FloatingShell(
                    tabs = tabs,
                    selectedId = selectedTab,
                    onSelect = { selectedTab = it },
                    topBar = {
                        GitBuildTopBar(
                            statusText = statusLine,
                            hasUnreadAlert = blockedCount > 0,
                            onBellClick = { showNotificationsSheet = true },
                        )
                    },
                ) { padding ->
                    Crossfade(targetState = selectedTab, label = "tab") { tab ->
                        when (tab) {
                            Tabs.HOME -> HomeScreen(
                                state = scanState,
                                settings = settings,
                                history = history,
                                contentPadding = padding,
                                onInputChange = viewModel::onInputChange,
                                onScan = { viewModel.onInputChange(it); viewModel.scan() },
                                onPaste = { viewModel.onInputChange(it) },
                                onOpenReport = {
                                    viewModel.openReport(it)
                                    selectedTab = Tabs.REPORT
                                },
                                onOpenSettings = { selectedTab = Tabs.SETTINGS },
                            )
                            Tabs.REPORT -> ReportScreen(
                                report = scanState.report,
                                contentPadding = padding,
                                onRescan = { url ->
                                    selectedTab = Tabs.HOME
                                    viewModel.onInputChange(url)
                                    viewModel.scan()
                                },
                                onBackToHome = { selectedTab = Tabs.HOME },
                            )
                            Tabs.HISTORY -> HistoryScreen(
                                items = history,
                                contentPadding = padding,
                                onOpen = {
                                    viewModel.openReport(it)
                                    selectedTab = Tabs.REPORT
                                },
                                onRemove = { viewModel.deleteHistoryItem(it.id) },
                                onClearAll = viewModel::clearHistory,
                                onStartScan = { selectedTab = Tabs.HOME },
                            )
                            Tabs.SETTINGS -> SettingsScreen(
                                settings = settings,
                                otaState = ota,
                                contentPadding = padding,
                                onToggleNetwork = viewModel::setNetworkAllowed,
                                onToggleOnlineReputation = viewModel::setOnlineReputationAllowed,
                                onToggleExternal = viewModel::setExternalAllowed,
                                onUpdateSafeBrowsingKey = viewModel::setSafeBrowsingApiKey,
                                onToggleDark = viewModel::setDarkTheme,
                                onToggleGuard = viewModel::setBrowserGuard,
                                onToggleGuardOnlyDangerous = viewModel::setGuardOnlyDangerous,
                                onCheckUpdates = { scope.launch { viewModel.ota.checkForUpdate() } },
                                onDownloadUpdate = { scope.launch { viewModel.ota.download(it) } },
                                onInstallUpdate = viewModel.ota::install,
                            )
                        }
                    }
                }

                if (showNotificationsSheet) {
                    AlertDialog(
                        onDismissRequest = { showNotificationsSheet = false },
                        containerColor = colors.bg2,
                        titleContentColor = colors.ink,
                        textContentColor = colors.inkSubtle,
                        title = { Text("مركز إشعارات الحماية") },
                        text = {
                            Column {
                                Text(
                                    if (blockedCount > 0) {
                                        "رصد المحرك $blockedCount رابطًا خطيرًا في سجل الفحوصات المحفوظ على جهازك."
                                    } else {
                                        "جميع طبقات الفحص الست تعمل بشكل سليم ولا توجد تنبيهات خطيرة جديدة."
                                    },
                                )
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showNotificationsSheet = false }) {
                                Text("تم", color = colors.goldText)
                            }
                        },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncoming(intent)
    }

    private fun handleIncoming(intent: Intent?) {
        val url = UrlIntake.fromIntent(intent) ?: return
        if (intent?.action == Intent.ACTION_VIEW && LinkGuardApp.from(this).settings.settings.value.browserGuard) {
            startActivity(Intent(this, LinkGuardActivity::class.java).putExtra(LinkGuardActivity.EXTRA_URL, url))
        } else {
            viewModel.consumeInputFromShare(url)
        }
    }
}

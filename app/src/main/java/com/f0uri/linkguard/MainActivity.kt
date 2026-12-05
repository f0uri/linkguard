package com.f0uri.linkguard

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.f0uri.linkguard.data.UrlIntake
import com.f0uri.linkguard.engine.model.ScanReport
import com.f0uri.linkguard.ui.ScanViewModel
import com.f0uri.linkguard.ui.components.MidnightBackdrop
import com.f0uri.linkguard.ui.guard.LinkGuardActivity
import com.f0uri.linkguard.ui.history.HistoryScreen
import com.f0uri.linkguard.ui.home.HomeScreen
import com.f0uri.linkguard.ui.report.ReportScreen
import com.f0uri.linkguard.ui.settings.SettingsScreen
import com.f0uri.linkguard.ui.theme.LinkGuardTheme
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/** Screens of the single-activity Compose app. */
private enum class Destination { HOME, REPORT, HISTORY, SETTINGS }

class MainActivity : ComponentActivity() {

    private val viewModel: ScanViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIncoming(this, intent, viewModel)
        setContent {
            LinkGuardTheme {
                MidnightBackdrop {
                    LinkGuardApp(viewModel = viewModel)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncoming(this, intent, viewModel)
    }

    /** Shares from other apps and "open with LinkGuard" links land here. */
    private fun handleIncoming(context: Context, intent: Intent?, viewModel: ScanViewModel) {
        val app = LinkGuardApp.from(context)
        val incoming = UrlIntake.fromIntent(intent) ?: return
        val isView = intent?.action == Intent.ACTION_VIEW
        if (isView && app.settings.settings.value.browserGuard) {
            // Protection is on: screen the link before any browser sees it.
            context.startActivity(
                Intent(context, LinkGuardActivity::class.java).apply {
                    putExtra(LinkGuardActivity.EXTRA_URL, incoming)
                },
            )
            return
        }
        viewModel.consumeInputFromShare(incoming)
    }
}

@Composable
private fun LinkGuardApp(viewModel: ScanViewModel) {
    val state by viewModel.state.collectAsState()
    val recent by viewModel.history.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val updateState by viewModel.ota.state.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var destination by rememberSaveable { mutableStateOf(Destination.HOME) }
    var openedReport by remember { mutableStateOf<ScanReport?>(null) }

    // A finished scan takes the user straight to the report.
    LaunchedEffect(state.report?.id) {
        state.report?.let {
            openedReport = it
            destination = Destination.REPORT
        }
    }

    BackHandler(enabled = destination != Destination.HOME) {
        destination = Destination.HOME
        viewModel.dismissReport()
    }

    val statusPadding = WindowInsets.statusBars.asPaddingValues()
    val navPadding = WindowInsets.navigationBars.asPaddingValues()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = statusPadding.calculateTopPadding(), bottom = navPadding.calculateBottomPadding()),
    ) {
        AnimatedContent(
            targetState = destination,
            transitionSpec = {
                val forward = targetState.ordinal >= initialState.ordinal
                val enter = slideInHorizontally(tween(260)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(220))
                val exit = slideOutHorizontally(tween(260)) { if (forward) -it / 6 else it / 6 } + fadeOut(tween(180))
                enter togetherWith exit
            },
            label = "navigation",
        ) { screen ->
            when (screen) {
                Destination.HOME -> HomeScreen(
                    state = state,
                    recent = recent,
                    networkAllowed = settings.allowNetwork,
                    onInputChange = viewModel::onInputChange,
                    onScan = viewModel::scan,
                    onPaste = { viewModel.pasteFromClipboard(context) },
                    onClear = viewModel::clearInput,
                    onOpenReport = {
                        openedReport = it
                        viewModel.openReport(it)
                        destination = Destination.REPORT
                    },
                    onOpenHistory = { destination = Destination.HISTORY },
                    onOpenSettings = { destination = Destination.SETTINGS },
                )

                Destination.REPORT -> {
                    val report = openedReport ?: state.report
                    if (report == null) {
                        destination = Destination.HOME
                    } else {
                        ReportScreen(
                            report = report,
                            onBack = {
                                destination = Destination.HOME
                                viewModel.dismissReport()
                            },
                            onRescan = {
                                viewModel.rescan(report)
                                destination = Destination.HOME
                            },
                            onShare = { text -> UrlIntake.shareText(context, text, "تقرير LinkGuard") },
                        )
                    }
                }

                Destination.HISTORY -> HistoryScreen(
                    scans = recent,
                    onBack = { destination = Destination.HOME },
                    onOpen = {
                        openedReport = it
                        viewModel.openReport(it)
                        destination = Destination.REPORT
                    },
                    onDelete = viewModel::deleteHistoryItem,
                    onClearAll = viewModel::clearHistory,
                )

                Destination.SETTINGS -> SettingsScreen(
                    settings = settings,
                    updateState = updateState,
                    onBack = { destination = Destination.HOME },
                    onNetworkChange = viewModel::setNetworkAllowed,
                    onExternalChange = viewModel::setExternalAllowed,
                    onDarkThemeChange = viewModel::setDarkTheme,
                    onBrowserGuardChange = viewModel::setBrowserGuard,
                    onGuardOnlyDangerousChange = viewModel::setGuardOnlyDangerous,
                    onCheckUpdate = { scope.launch { viewModel.ota.checkForUpdate() } },
                    onDownloadUpdate = { update -> scope.launch { viewModel.ota.download(update) } },
                    onInstallUpdate = { path -> viewModel.ota.install(path) },
                    onOpenInstallPermission = { viewModel.ota.openInstallPermissionSettings() },
                    onDismissUpdate = { viewModel.ota.reset() },
                )
            }
        }
    }
}

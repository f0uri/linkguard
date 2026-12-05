package com.f0uri.linkguard.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.f0uri.linkguard.LinkGuardApp
import com.f0uri.linkguard.data.AppSettings
import com.f0uri.linkguard.data.OtaUpdater
import com.f0uri.linkguard.data.UrlIntake
import com.f0uri.linkguard.engine.ParsedUrl
import com.f0uri.linkguard.engine.ScanEngine
import com.f0uri.linkguard.engine.ScanOptions
import com.f0uri.linkguard.engine.model.LayerId
import com.f0uri.linkguard.engine.model.LayerResult
import com.f0uri.linkguard.engine.model.ScanEvent
import com.f0uri.linkguard.engine.model.ScanReport
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Everything the screens need while a scan is in flight or finished. */
data class ScanUiState(
    val input: String = "",
    val isScanning: Boolean = false,
    val activeLayer: LayerId? = null,
    val completedLayers: List<LayerResult> = emptyList(),
    val report: ScanReport? = null,
    val error: String? = null,
    val scannedCount: Int = 0,
    val dangerousCount: Int = 0,
    val lastBlockedAt: Long? = null,
)

class ScanViewModel(application: Application) : AndroidViewModel(application) {

    private val app = LinkGuardApp.from(application)

    private val _state = MutableStateFlow(ScanUiState())
    val state: StateFlow<ScanUiState> = _state.asStateFlow()

    val settings: StateFlow<AppSettings> = app.settings.settings
    val history = app.history.scans
    val ota: OtaUpdater get() = app.ota

    private var scanJob: Job? = null

    init {
        viewModelScope.launch {
            app.history.refresh()
            app.history.scans.collect { scans ->
                _state.update {
                    it.copy(
                        scannedCount = scans.size,
                        dangerousCount = scans.count { report -> report.riskLevel.isDangerous },
                    )
                }
            }
        }
    }

    fun onInputChange(value: String) {
        _state.update { it.copy(input = value, error = null) }
    }

    fun pasteFromClipboard(context: Context) {
        val pasted = UrlIntake.fromClipboard(context)
        if (pasted == null) {
            _state.update { it.copy(error = "paste_empty") }
        } else {
            _state.update { it.copy(input = pasted, error = null) }
        }
    }

    fun consumeInputFromShare(raw: String?) {
        val value = UrlIntake.extractFromText(raw) ?: raw
        if (!value.isNullOrBlank()) {
            onInputChange(value)
            scan()
        }
    }

    fun clearInput() {
        _state.update { it.copy(input = "", error = null) }
    }

    fun scan() {
        val current = _state.value
        if (current.isScanning) return
        val target = current.input.trim()
        if (target.isEmpty() || !ParsedUrl.looksLikeUrl(target)) {
            _state.update { it.copy(error = "invalid_url") }
            return
        }
        startScan(target, app.settings.settings.value)
    }

    private fun startScan(url: String, prefs: AppSettings) {
        scanJob?.cancel()
        _state.update {
            it.copy(
                isScanning = true,
                report = null,
                activeLayer = null,
                completedLayers = emptyList(),
                error = null,
            )
        }
        val engine: ScanEngine = app.engineFor(prefs.allowNetwork || prefs.allowOnlineReputation)
        val options = ScanOptions(
            allowNetwork = prefs.allowNetwork,
            allowOnlineReputation = prefs.allowOnlineReputation,
            allowExternalReputation = prefs.allowExternalReputation,
        )
        scanJob = viewModelScope.launch {
            engine.scan(url, options).collect { event ->
                when (event) {
                    is ScanEvent.LayerStarted -> _state.update { it.copy(activeLayer = event.layer) }
                    is ScanEvent.LayerFinished -> _state.update {
                        it.copy(
                            completedLayers = it.completedLayers + event.result,
                            activeLayer = null,
                        )
                    }
                    is ScanEvent.Completed -> {
                        _state.update {
                            it.copy(
                                isScanning = false,
                                activeLayer = null,
                                completedLayers = event.report.layers,
                                report = event.report,
                            )
                        }
                        app.history.save(event.report)
                    }
                    is ScanEvent.Failed -> _state.update {
                        it.copy(isScanning = false, activeLayer = null, error = event.message)
                    }
                }
            }
        }
    }

    fun rescan(report: ScanReport) {
        _state.update { it.copy(input = report.url) }
        startScan(report.url, app.settings.settings.value)
    }

    fun openReport(report: ScanReport) {
        _state.update { it.copy(input = report.url, report = report, completedLayers = report.layers) }
    }

    fun dismissReport() {
        _state.update { it.copy(report = null, completedLayers = emptyList()) }
    }

    fun deleteHistoryItem(id: String) {
        viewModelScope.launch { app.history.delete(id) }
    }

    fun clearHistory() {
        viewModelScope.launch { app.history.clear() }
    }

    fun loadFromGuard(context: Context, url: String) {
        // Share/guard entries always start a fresh scan so the verdict is current.
        _state.update { it.copy(input = url) }
        startScan(url, app.settings.settings.value)
    }

    /** Cancel any scan that is still running (used when leaving the screen). */
    fun cancelScan() {
        scanJob?.cancel()
        _state.update { it.copy(isScanning = false, activeLayer = null) }
    }

    fun setNetworkAllowed(value: Boolean) = app.settings.update { it.copy(allowNetwork = value) }
    fun setOnlineReputationAllowed(value: Boolean) = app.settings.update { it.copy(allowOnlineReputation = value) }
    fun setExternalAllowed(value: Boolean) = app.settings.update { it.copy(allowExternalReputation = value) }
    fun setSafeBrowsingApiKey(value: String) = app.settings.update { it.copy(safeBrowsingApiKey = value) }
    fun setDarkTheme(value: Boolean) = app.settings.update { it.copy(darkTheme = value) }
    fun setBrowserGuard(value: Boolean) = app.settings.update { it.copy(browserGuard = value) }
    fun setGuardOnlyDangerous(value: Boolean) = app.settings.update { it.copy(guardWarnOnlyDangerous = value) }
}

package com.f0uri.linkguard

import android.app.Application
import com.f0uri.linkguard.data.HistoryStore
import com.f0uri.linkguard.data.OtaUpdater
import com.f0uri.linkguard.data.SettingsStore
import com.f0uri.linkguard.engine.ScanEngine
import com.f0uri.linkguard.engine.net.OnlineReputationClient
import com.f0uri.linkguard.engine.net.PlatformNetworkProbe

/**
 * Manual dependency container. The app intentionally ships without a DI framework:
 * one process, one graph, readable at a glance.
 */
class LinkGuardApp : Application() {

    lateinit var history: HistoryStore
        private set
    lateinit var settings: SettingsStore
        private set
    lateinit var ota: OtaUpdater
        private set

    private val probe by lazy { PlatformNetworkProbe() }

    private val reputationClient by lazy {
        OnlineReputationClient(
            cacheDir = cacheDir,
            safeBrowsingApiKeyProvider = { settings.settings.value.safeBrowsingApiKey },
        )
    }

    /** Structural layers only; no socket is opened for this engine. */
    val offlineEngine by lazy { ScanEngine(com.f0uri.linkguard.engine.net.OfflineProbe) }

    val onlineEngine by lazy { ScanEngine(probe = probe, reputationSource = reputationClient) }

    fun engineFor(allowNetwork: Boolean): ScanEngine = if (allowNetwork) onlineEngine else offlineEngine

    override fun onCreate() {
        super.onCreate()
        history = HistoryStore(this)
        settings = SettingsStore(this)
        ota = OtaUpdater(this)
        instance = this
    }

    companion object {
        lateinit var instance: LinkGuardApp
            private set

        fun from(context: android.content.Context): LinkGuardApp =
            context.applicationContext as LinkGuardApp
    }
}

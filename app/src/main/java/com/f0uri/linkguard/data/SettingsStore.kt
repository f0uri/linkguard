package com.f0uri.linkguard.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** User-visible privacy switches. Everything that leaves the device is opt-in. */
data class AppSettings(
    val allowNetwork: Boolean = false,
    /** Privacy-preserving online reputation check (URLhaus/OpenPhish domain feeds + 4-byte SHA-256 hash prefix). */
    val allowOnlineReputation: Boolean = true,
    /** Explicit consent required before sending the full URL to any external reputation API. */
    val allowExternalReputation: Boolean = false,
    /** Optional user-provided Google Safe Browsing API key (never hardcoded in source). */
    val safeBrowsingApiKey: String = "",
    val darkTheme: Boolean = true,
    val browserGuard: Boolean = true,
    val guardWarnOnlyDangerous: Boolean = true,
)

class SettingsStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings

    private fun load(): AppSettings = AppSettings(
        allowNetwork = prefs.getBoolean(KEY_NETWORK, false),
        allowOnlineReputation = prefs.getBoolean(KEY_ONLINE_REPUTATION, true),
        allowExternalReputation = prefs.getBoolean(KEY_EXTERNAL, false),
        safeBrowsingApiKey = prefs.getString(KEY_GSB_API_KEY, "").orEmpty(),
        darkTheme = prefs.getBoolean(KEY_DARK, true),
        browserGuard = prefs.getBoolean(KEY_GUARD, true),
        guardWarnOnlyDangerous = prefs.getBoolean(KEY_GUARD_ONLY_DANGEROUS, true),
    )

    fun update(transform: (AppSettings) -> AppSettings) {
        val next = transform(_settings.value)
        prefs.edit()
            .putBoolean(KEY_NETWORK, next.allowNetwork)
            .putBoolean(KEY_ONLINE_REPUTATION, next.allowOnlineReputation)
            .putBoolean(KEY_EXTERNAL, next.allowExternalReputation)
            .putString(KEY_GSB_API_KEY, next.safeBrowsingApiKey.trim())
            .putBoolean(KEY_DARK, next.darkTheme)
            .putBoolean(KEY_GUARD, next.browserGuard)
            .putBoolean(KEY_GUARD_ONLY_DANGEROUS, next.guardWarnOnlyDangerous)
            .apply()
        _settings.value = next
    }

    private companion object {
        const val KEY_NETWORK = "allow_direct_network_with_consent_v101"
        const val KEY_ONLINE_REPUTATION = "allow_online_reputation"
        const val KEY_EXTERNAL = "allow_external"
        const val KEY_GSB_API_KEY = "gsb_api_key"
        const val KEY_DARK = "dark_theme"
        const val KEY_GUARD = "browser_guard"
        const val KEY_GUARD_ONLY_DANGEROUS = "guard_only_dangerous"
    }
}

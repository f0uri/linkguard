package com.f0uri.linkguard.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** User-visible privacy switches. Everything that leaves the device is opt-in. */
data class AppSettings(
    val allowNetwork: Boolean = true,
    val allowExternalReputation: Boolean = false,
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
        allowNetwork = prefs.getBoolean(KEY_NETWORK, true),
        allowExternalReputation = prefs.getBoolean(KEY_EXTERNAL, false),
        darkTheme = prefs.getBoolean(KEY_DARK, true),
        browserGuard = prefs.getBoolean(KEY_GUARD, true),
        guardWarnOnlyDangerous = prefs.getBoolean(KEY_GUARD_ONLY_DANGEROUS, true),
    )

    fun update(transform: (AppSettings) -> AppSettings) {
        val next = transform(_settings.value)
        prefs.edit()
            .putBoolean(KEY_NETWORK, next.allowNetwork)
            .putBoolean(KEY_EXTERNAL, next.allowExternalReputation)
            .putBoolean(KEY_DARK, next.darkTheme)
            .putBoolean(KEY_GUARD, next.browserGuard)
            .putBoolean(KEY_GUARD_ONLY_DANGEROUS, next.guardWarnOnlyDangerous)
            .apply()
        _settings.value = next
    }

    private companion object {
        const val KEY_NETWORK = "allow_network"
        const val KEY_EXTERNAL = "allow_external"
        const val KEY_DARK = "dark_theme"
        const val KEY_GUARD = "browser_guard"
        const val KEY_GUARD_ONLY_DANGEROUS = "guard_only_dangerous"
    }
}

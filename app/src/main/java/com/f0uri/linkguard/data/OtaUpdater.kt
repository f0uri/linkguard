package com.f0uri.linkguard.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.f0uri.linkguard.BuildConfig
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Over-the-air update state machine used by the settings screen. */
sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class Available(
        val versionName: String,
        val versionCode: Int,
        val notes: String,
        val downloadUrl: String,
        val sizeBytes: Long,
    ) : UpdateState
    data object UpToDate : UpdateState
    data class Downloading(val progress: Int) : UpdateState
    data class ReadyToInstall(val apkPath: String) : UpdateState
    data class NeedsInstallPermission(val apkPath: String) : UpdateState
    data class Failed(val message: String) : UpdateState
}

/**
 * Checks the latest GitHub release of the project (the same repository that CI builds
 * from) and installs the attached APK through the system installer. No silent installs:
 * the user always confirms both the download and the installation.
 */
class OtaUpdater(
    private val context: Context,
    private val feedUrl: String = BuildConfig.OTA_FEED_URL,
) {

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state

    val currentVersionName: String get() = BuildConfig.VERSION_NAME
    val currentVersionCode: Int get() = BuildConfig.VERSION_CODE

    suspend fun checkForUpdate() = withContext(Dispatchers.IO) {
        _state.value = UpdateState.Checking
        try {
            val connection = (URL(feedUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "LinkGuard/${BuildConfig.VERSION_NAME}")
            }
            try {
                if (connection.responseCode !in 200..299) {
                    _state.value = UpdateState.Failed("تعذّر الوصول إلى خادم التحديثات (${connection.responseCode})")
                    return@withContext
                }
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val tag = json.optString("tag_name").removePrefix("v")
                val notes = json.optString("body").ifBlank { "تحديث جديد يتضمن تحسينات في محرك الفحص." }
                val apk = json.optJSONArray("assets")?.let { assets ->
                    (0 until assets.length())
                        .map { assets.getJSONObject(it) }
                        .firstOrNull { it.optString("name").endsWith(".apk", ignoreCase = true) }
                }
                if (apk == null) {
                    _state.value = UpdateState.Failed("لا يتوفر ملف APK في آخر إصدار")
                    return@withContext
                }
                val remoteCode = parseVersionCode(tag)
                if (remoteCode <= BuildConfig.VERSION_CODE) {
                    _state.value = UpdateState.UpToDate
                } else {
                    _state.value = UpdateState.Available(
                        versionName = tag,
                        versionCode = remoteCode,
                        notes = notes.take(600),
                        downloadUrl = apk.optString("browser_download_url"),
                        sizeBytes = apk.optLong("size"),
                    )
                }
            } finally {
                connection.disconnect()
            }
        } catch (e: Exception) {
            _state.value = UpdateState.Failed(e.message ?: "خطأ غير معروف أثناء التحقق")
        }
    }

    suspend fun download(update: UpdateState.Available) = withContext(Dispatchers.IO) {
        try {
            val dir = File(context.cacheDir, "updates").apply { mkdirs() }
            val target = File(dir, "linkguard-${update.versionName}.apk")
            if (target.exists()) target.delete()

            val connection = (URL(update.downloadUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "LinkGuard/${BuildConfig.VERSION_NAME}")
            }
            connection.inputStream.use { input ->
                val total = connection.contentLengthLong.takeIf { it > 0 } ?: update.sizeBytes
                var copied = 0L
                var lastPercent = -1
                target.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        copied += read
                        if (total > 0) {
                            val percent = ((copied * 100) / total).toInt().coerceIn(0, 100)
                            if (percent != lastPercent && percent % 5 == 0) {
                                lastPercent = percent
                                _state.value = UpdateState.Downloading(percent)
                            }
                        }
                    }
                }
            }
            connection.disconnect()

            if (!target.exists() || target.length() < 1024) {
                _state.value = UpdateState.Failed("الملف الذي نُزّل تالف")
                return@withContext
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                !context.packageManager.canRequestPackageInstalls()
            ) {
                _state.value = UpdateState.NeedsInstallPermission(target.absolutePath)
            } else {
                _state.value = UpdateState.ReadyToInstall(target.absolutePath)
            }
        } catch (e: Exception) {
            _state.value = UpdateState.Failed(e.message ?: "فشل تنزيل التحديث")
        }
    }

    /** Opens the system installer for a downloaded APK. */
    fun install(apkPath: String) {
        val file = File(apkPath)
        if (!file.exists()) {
            _state.value = UpdateState.Failed("ملف التحديث غير موجود")
            return
        }
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.ota",
            file,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
            .onFailure { _state.value = UpdateState.Failed("لا يمكن فتح مثبّت الحزم") }
    }

    /** Sends the user to the "install unknown apps" screen for LinkGuard. */
    fun openInstallPermissionSettings() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
            .onFailure {
                runCatching {
                    context.startActivity(
                        Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
            }
    }

    fun reset() {
        _state.value = UpdateState.Idle
    }

    /** "1.4.2" -> 10402, matching the versionCode convention used by CI. */
    private fun parseVersionCode(tag: String): Int {
        val parts = tag.split('.', '-').filter { it.toIntOrNull() != null }.mapNotNull { it.toIntOrNull() }
        return when (parts.size) {
            0 -> 0
            1 -> parts[0] * 10_000
            2 -> parts[0] * 10_000 + parts[1] * 100
            else -> parts[0] * 10_000 + parts[1] * 100 + parts[2]
        }
    }
}

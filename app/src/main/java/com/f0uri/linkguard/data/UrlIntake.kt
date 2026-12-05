package com.f0uri.linkguard.data

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import com.f0uri.linkguard.engine.ParsedUrl

/** Extracts the first usable URL from a share intent / clipboard / raw text. */
object UrlIntake {

    private val URL_IN_TEXT = Regex("""https?://[^\s<>"']+""", RegexOption.IGNORE_CASE)
    private val ANY_TLD_IN_TEXT = Regex(
        """(?:^|\s)((?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\.)+[a-z]{2,24}(?:/[^\s]*)?)""",
        RegexOption.IGNORE_CASE,
    )

    /** Pulls a URL out of an ACTION_SEND intent produced by other apps. */
    fun fromIntent(intent: Intent?): String? {
        if (intent == null) return null
        val action = intent.action
        if (action != Intent.ACTION_SEND && action != Intent.ACTION_VIEW && action != Intent.ACTION_PROCESS_TEXT) {
            return null
        }
        // View intents carry the link in the data URI.
        intent.dataString?.let { return clean(it) }
        val text = intent.getStringExtra(Intent.EXTRA_TEXT)
            ?: intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
            ?: intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()
        return extractFromText(text)
    }

    fun extractFromText(text: String?): String? {
        val value = text?.trim().orEmpty()
        if (value.isEmpty()) return null
        URL_IN_TEXT.find(value)?.let { return clean(it.value) }
        ANY_TLD_IN_TEXT.find(value)?.let { return clean(it.groupValues[1]) }
        return if (ParsedUrl.looksLikeUrl(value)) clean(value) else null
    }

    fun clean(raw: String): String {
        var value = raw.trim()
        // Trailing punctuation from chat apps and punctuation-heavy languages.
        while (value.isNotEmpty() && value.last() in ".,;:!?)]}\"'»…") {
            value = value.dropLast(1)
        }
        value = value.substringBefore('"').substringBefore('<')
        return value
    }

    fun fromClipboard(context: Context): String? {
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
        val clip = manager.primaryClip ?: return null
        if (clip.itemCount == 0) return null
        val text = clip.getItemAt(0).coerceToText(context)?.toString()
        return extractFromText(text)
    }

    /** True when the clipboard holds something we would offer to paste. */
    fun clipboardHasLink(context: Context): Boolean = fromClipboard(context) != null

    fun shareText(context: Context, text: String, subject: String = "LinkGuard") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, subject))
    }
}

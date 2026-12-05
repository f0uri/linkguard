package com.f0uri.linkguard.engine

/** Text normalisation helpers shared by the phishing heuristics. */
object TextNorm {

    private val DIACRITICS = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06DC\\u06DF-\\u06E8\\u06EA-\\u06ED]")

    /** Arabic-aware normalisation: strip tashkeel, unify alef/ya/ta-marbuta. */
    fun arabic(input: String): String {
        var out = DIACRITICS.replace(input, "")
        out = out.replace('\u0623', '\u0627') // أ
            .replace('\u0625', '\u0627') // إ
            .replace('\u0622', '\u0627') // آ
            .replace('\u0649', '\u064A') // ى -> ي
            .replace('\u0629', '\u0647') // ة -> ه
            .replace('\u0640', ' ')      // tatweel
        return out
    }

    /** Percent-decoded, lowercased form used for keyword matching. */
    fun decoded(raw: String): String {
        val decoded = try {
            java.net.URLDecoder.decode(raw.replace("+", "%2B"), "UTF-8")
        } catch (_: Exception) {
            raw
        }
        return arabic(decoded.lowercase())
    }

    fun containsArabic(input: String): Boolean =
        input.any { it in '\u0600'..'\u06FF' || it in '\u0750'..'\u077F' || it in '\uFB50'..'\uFDFF' || it in '\uFE70'..'\uFEFF' }

    fun hasWord(input: String, word: String): Boolean {
        if (word.isEmpty()) return false
        val boundaryBefore = Regex("(^|[^\\p{L}])" + Regex.escape(word))
        val boundaryAfter = Regex(Regex.escape(word) + "([^\\p{L}]|$)")
        return if (word.any { it in '\u0600'..'\u06FF' }) {
            // Arabic words are glued to prefixes: fall back to a plain "contains".
            input.contains(word)
        } else {
            boundaryBefore.containsMatchIn(input) || boundaryAfter.containsMatchIn(input) || input == word
        }
    }

    /** Folds homoglyphs and suspicious punctuation to their Latin look-alike. */
    fun foldHomoglyphs(input: String): String = buildString(input.length) {
        for (ch in input) {
            append(Heuristics.HOMOGLYPHS[ch] ?: ch)
        }
    }

    /** True when any character is outside plain ASCII. */
    fun hasNonAscii(input: String): Boolean = input.any { it.code > 127 }

    /** Simple entropy-ish measure: count of digits and dashes inside a label. */
    fun digitRatio(input: String): Double {
        if (input.isEmpty()) return 0.0
        return input.count { it.isDigit() }.toDouble() / input.length
    }

    /**
     * Attempts to decode a URL-safe or standard Base64 path token when the decoded bytes
     * are strictly printable ASCII and look like an obfuscated route (contains `/`, `?`, `=`, `:`)
     * so normal words and UUIDs never trigger false positives.
     */
    fun decodeBase64Route(segment: String): String? {
        val clean = segment.trim().trimEnd('=')
        if (clean.length < 16 || clean.length > 512) return null
        if (!clean.all { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' || it == '-' || it == '_' || it == '+' || it == '/' }) {
            return null
        }
        // Require mixed case or digits typical of Base64 payloads, not plain lowercase words.
        val hasUpper = clean.any { it in 'A'..'Z' }
        val hasLower = clean.any { it in 'a'..'z' }
        if (!hasUpper || !hasLower) return null

        val standard = clean.replace('-', '+').replace('_', '/')
        val padLen = (4 - (standard.length % 4)) % 4
        val padded = standard + "=".repeat(padLen)
        val bytes = try {
            java.util.Base64.getDecoder().decode(padded)
        } catch (_: IllegalArgumentException) {
            return null
        }
        if (bytes.isEmpty()) return null
        // Every byte must be printable ASCII (0x20..0x7E)
        if (!bytes.all { it in 0x20..0x7E }) return null
        val text = String(bytes, Charsets.US_ASCII)
        // Must resemble a hidden route, redirect target, or locale-routed campaign path
        val hasRouteShape = text.contains('/') || text.contains("http") || text.contains('=') || text.contains('?')
        return if (hasRouteShape && text.length >= 8) text else null
    }
}

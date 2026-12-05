package com.f0uri.linkguard.engine

import java.net.URI
import java.net.URLDecoder

/**
 * Structural breakdown of a URL. Pure string work — no network, no Android APIs —
 * so it runs instantly and can be unit tested on the JVM.
 */
data class ParsedUrl(
    val raw: String,
    val normalized: String,
    val scheme: String,
    val userInfo: String?,
    val host: String,
    val port: Int,
    val path: String,
    val query: String,
    val fragment: String,
) {
    val hasScheme: Boolean get() = scheme.isNotEmpty()
    val isWebScheme: Boolean get() = scheme == "http" || scheme == "https"
    val usesHttps: Boolean get() = scheme == "https"
    val hostLower: String get() = host.lowercase()
    val pathSegments: List<String> get() = path.split('/').filter { it.isNotEmpty() }
    val queryParams: Map<String, String> get() = parseQuery(query)
    val lowercased: String get() = raw.lowercase()

    companion object {
        private val SCHEME_RE = Regex("^([a-zA-Z][a-zA-Z0-9+.\\-]*):")
        private val IPV4 = Regex("^\\d{1,3}(\\.\\d{1,3}){3}$")

        fun isIpv4(host: String): Boolean = IPV4.matches(host)

        /** Accepts bare domains ("example.com/login") by assuming https. */
        fun parse(input: String): ParsedUrl {
            val trimmed = input.trim()
            val withScheme = if (SCHEME_RE.containsMatchIn(trimmed)) {
                trimmed
            } else {
                "https://$trimmed"
            }
            val scheme = SCHEME_RE.find(withScheme)?.groupValues?.get(1)?.lowercase().orEmpty()

            var authority = ""
            var path = ""
            var query = ""
            var fragment = ""
            if (scheme.isNotEmpty()) {
                val rest = withScheme.substringAfter(':', "")
                val afterSlashes = rest.removePrefix("//")
                val hadSlashes = rest.startsWith("//")
                if (hadSlashes) {
                    val split = afterSlashes.indexOfFirst { it == '/' || it == '?' || it == '#' }
                    authority = if (split >= 0) afterSlashes.substring(0, split) else afterSlashes
                    val tail = if (split >= 0) afterSlashes.substring(split) else ""
                    val hashIdx = tail.indexOf('#')
                    fragment = if (hashIdx >= 0) tail.substring(hashIdx + 1) else ""
                    val noFragment = if (hashIdx >= 0) tail.substring(0, hashIdx) else tail
                    val qIdx = noFragment.indexOf('?')
                    query = if (qIdx >= 0) noFragment.substring(qIdx + 1) else ""
                    path = if (qIdx >= 0) noFragment.substring(0, qIdx) else noFragment
                } else {
                    // mailto:, javascript:, data: ...
                    path = rest
                }
            }

            var userInfo: String? = null
            var hostPort = authority
            val atIdx = authority.lastIndexOf('@')
            if (atIdx >= 0) {
                userInfo = authority.substring(0, atIdx)
                hostPort = authority.substring(atIdx + 1)
            }

            var host = hostPort
            var port = -1
            if (hostPort.startsWith("[")) {
                // IPv6 literal
                val end = hostPort.indexOf(']')
                if (end > 0) {
                    host = hostPort.substring(0, end + 1)
                    val afterBracket = hostPort.substring(end + 1)
                    if (afterBracket.startsWith(":")) {
                        port = afterBracket.drop(1).toIntOrNull() ?: -1
                    }
                }
            } else {
                val colon = hostPort.lastIndexOf(':')
                if (colon >= 0) {
                    val maybePort = hostPort.substring(colon + 1)
                    if (maybePort.all { it.isDigit() } && maybePort.isNotEmpty()) {
                        port = maybePort.toIntOrNull() ?: -1
                        host = hostPort.substring(0, colon)
                    }
                }
            }

            host = host.trimEnd('.')
            val normalized = buildString {
                if (scheme.isNotEmpty()) append(scheme).append("://")
                if (authority.isNotEmpty()) append(authority)
                append(path)
                if (query.isNotEmpty()) append('?').append(query)
                if (fragment.isNotEmpty()) append('#').append(fragment)
            }

            return ParsedUrl(
                raw = trimmed,
                normalized = normalized,
                scheme = scheme,
                userInfo = userInfo,
                host = host,
                port = port,
                path = path.ifEmpty { "/" },
                query = query,
                fragment = fragment,
            )
        }

        fun parseQuery(query: String): Map<String, String> {
            if (query.isBlank()) return emptyMap()
            return query.split('&').mapNotNull { pair ->
                if (pair.isBlank()) return@mapNotNull null
                val idx = pair.indexOf('=')
                val key = if (idx >= 0) pair.substring(0, idx) else pair
                val value = if (idx >= 0) pair.substring(idx + 1) else ""
                decode(key) to decode(value)
            }.toMap()
        }

        private fun decode(value: String): String = try {
            URLDecoder.decode(value, "UTF-8")
        } catch (_: Exception) {
            value
        }

        /** Best effort: true when the input is a syntactically plausible web address. */
        fun looksLikeUrl(input: String): Boolean {
            val trimmed = input.trim()
            if (trimmed.isEmpty() || trimmed.contains(' ')) return false
            val parsed = parse(trimmed)
            if (!parsed.isWebScheme) {
                return parsed.scheme in setOf("ftp", "tel", "mailto", "whatsapp", "tg", "intent")
            }
            return parsed.host.isNotBlank() && (parsed.host.contains('.') || isIpv4(parsed.host) || parsed.host == "localhost")
        }

        /** Safe wrapper used by UI code. */
        fun tryParse(input: String): ParsedUrl? = try {
            parse(input)
        } catch (_: Exception) {
            null
        }

        @Suppress("unused")
        private fun viaUri(input: String): URI? = runCatching { URI(input) }.getOrNull()
    }
}

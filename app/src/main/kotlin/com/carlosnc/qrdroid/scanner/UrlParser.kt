package com.carlosnc.qrdroid.scanner

import java.net.URI
import java.net.URLDecoder

enum class UrlSecurity {
    SECURE_HTTPS,
    INSECURE_HTTP,
    OTHER
}

data class ParsedUrl(
    val rawUrl: String,
    val normalizedUrl: String,
    val scheme: String,
    val security: UrlSecurity,
    val host: String,
    val displayHost: String,
    val pathSegments: List<String>,
    val queryParams: List<Pair<String, String>>,
    val fragment: String?,
    val isShortened: Boolean,
    val isIpAddress: Boolean
) {
    val readablePath: String
        get() = pathSegments.joinToString(" › ")
}

object UrlParser {

    private val shortenerHosts = setOf(
        "bit.ly",
        "bitly.com",
        "tinyurl.com",
        "t.co",
        "goo.gl",
        "ow.ly",
        "is.gd",
        "v.gd",
        "rebrand.ly",
        "shorturl.at",
        "cutt.ly",
        "rb.gy",
        "short.io",
        "tiny.cc",
        "s.id",
        "encurtador.com.br",
        "abre.ai",
        "migre.me"
    )

    private val ipv4Regex = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")

    fun parse(rawInput: String): ParsedUrl {
        val trimmed = rawInput.trim()
        val hasScheme = trimmed.contains("://")
        val normalized = if (hasScheme) trimmed else "https://$trimmed"

        val uri = runCatching { URI(normalized.replace(" ", "%20")) }.getOrNull()

        val rawScheme = (uri?.scheme ?: if (hasScheme) trimmed.substringBefore("://") else "https")
            .lowercase()

        val security = when {
            !hasScheme -> UrlSecurity.SECURE_HTTPS
            rawScheme == "https" -> UrlSecurity.SECURE_HTTPS
            rawScheme == "http" -> UrlSecurity.INSECURE_HTTP
            else -> UrlSecurity.OTHER
        }

        val host = (uri?.host ?: extractFallbackHost(normalized)).lowercase()
        val displayHost = host.removePrefix("www.").ifBlank { trimmed }

        val rawPath = uri?.rawPath.orEmpty()
        val pathSegments = rawPath
            .split('/')
            .filter { it.isNotBlank() }
            .map { safeDecode(it) }

        val queryParams = parseQuery(uri?.rawQuery)
        val fragment = uri?.rawFragment?.takeIf { it.isNotBlank() }?.let { safeDecode(it) }

        val isShortened = displayHost in shortenerHosts
        val isIpAddress = ipv4Regex.matches(host) || (host.startsWith("[") && host.endsWith("]"))

        return ParsedUrl(
            rawUrl = trimmed,
            normalizedUrl = normalized,
            scheme = rawScheme,
            security = security,
            host = host,
            displayHost = displayHost,
            pathSegments = pathSegments,
            queryParams = queryParams,
            fragment = fragment,
            isShortened = isShortened,
            isIpAddress = isIpAddress
        )
    }

    private fun extractFallbackHost(urlWithScheme: String): String {
        val withoutScheme = urlWithScheme.substringAfter("://", urlWithScheme)
        val authority = withoutScheme.substringBefore('/').substringBefore('?').substringBefore('#')
        val withoutUserInfo = authority.substringAfterLast('@')
        return withoutUserInfo.substringBefore(':')
    }

    private fun parseQuery(rawQuery: String?): List<Pair<String, String>> {
        if (rawQuery.isNullOrBlank()) return emptyList()
        return rawQuery
            .split('&')
            .filter { it.isNotBlank() }
            .map { pair ->
                val idx = pair.indexOf('=')
                if (idx >= 0) {
                    safeDecode(pair.substring(0, idx)) to safeDecode(pair.substring(idx + 1))
                } else {
                    safeDecode(pair) to ""
                }
            }
    }

    private fun safeDecode(segment: String): String =
        runCatching { URLDecoder.decode(segment, "UTF-8") }.getOrDefault(segment)
}

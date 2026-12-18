package com.carlosnc.qrdroid.scanner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlParserTest {

    @Test
    fun parse_httpsUrlWithPathAndQuery_extractsStructuredParts() {
        val parsed = UrlParser.parse(
            "https://www.amazon.com.br/dp/B09V3KXJPB/ref=sr_1_1?keywords=usb+c&qid=171234#reviews"
        )

        assertEquals(UrlSecurity.SECURE_HTTPS, parsed.security)
        assertEquals("www.amazon.com.br", parsed.host)
        assertEquals("amazon.com.br", parsed.displayHost)
        assertEquals(listOf("dp", "B09V3KXJPB", "ref=sr_1_1"), parsed.pathSegments)
        assertEquals("dp › B09V3KXJPB › ref=sr_1_1", parsed.readablePath)
        assertEquals(2, parsed.queryParams.size)
        assertEquals("keywords" to "usb c", parsed.queryParams[0])
        assertEquals("reviews", parsed.fragment)
        assertFalse(parsed.isShortened)
        assertFalse(parsed.isIpAddress)
    }

    @Test
    fun parse_httpShortenedUrl_flagsInsecureAndShortener() {
        val parsed = UrlParser.parse("http://bit.ly/3xYzAbC")

        assertEquals(UrlSecurity.INSECURE_HTTP, parsed.security)
        assertEquals("bit.ly", parsed.displayHost)
        assertEquals(listOf("3xYzAbC"), parsed.pathSegments)
        assertTrue(parsed.isShortened)
    }

    @Test
    fun parse_urlWithoutScheme_normalizesAndExtractsHost() {
        val parsed = UrlParser.parse("www.developer.android.com/jetpack/compose")

        assertEquals("https://www.developer.android.com/jetpack/compose", parsed.normalizedUrl)
        assertEquals("developer.android.com", parsed.displayHost)
        assertEquals("jetpack › compose", parsed.readablePath)
    }

    @Test
    fun parse_ipAddressUrl_flagsIpAddress() {
        val parsed = UrlParser.parse("http://192.168.0.1:8080/admin")

        assertEquals(UrlSecurity.INSECURE_HTTP, parsed.security)
        assertEquals("192.168.0.1", parsed.displayHost)
        assertTrue(parsed.isIpAddress)
    }
}

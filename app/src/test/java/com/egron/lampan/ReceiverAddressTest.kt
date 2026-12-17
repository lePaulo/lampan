package com.egron.lampan

import org.junit.Assert.assertEquals
import org.junit.Test

class ReceiverAddressTest {
    @Test
    fun parsesIpv4WithAndWithoutPort() {
        assertEquals("192.168.4.226" to 5000, parseIpAndPort("192.168.4.226:5000"))
        assertEquals("192.168.4.226" to DEFAULT_AIRPLAY_PORT, parseIpAndPort("192.168.4.226"))
        assertEquals("192.168.4.226" to 5000, parseIpAndPort("  192.168.4.226:5000  "))
    }

    @Test
    fun parsesBracketedIpv6WithAndWithoutPort() {
        assertEquals("2001:861:3284:b490::fd6" to 5000, parseIpAndPort("[2001:861:3284:b490::fd6]:5000"))
        assertEquals("fe80::1" to DEFAULT_AIRPLAY_PORT, parseIpAndPort("[fe80::1]"))
        assertEquals("fe80::1" to 5000, parseIpAndPort("[fe80::1]:5000"))
    }

    @Test
    fun keepsABareIpv6AddressWholeInsteadOfInventingAPort() {
        // Regression: a discovered IPv6 address used to keep a bogus trailing
        // port ("2001:861:...:fd6:5000"), which failed with UnknownHostException.
        val address = "2001:861:3284:b490:e484:9f59:98fa:fd6"
        assertEquals(address to DEFAULT_AIRPLAY_PORT, parseIpAndPort(address))
    }

    @Test
    fun fallsBackToTheDefaultPortForAMissingOrInvalidPort() {
        assertEquals("192.168.4.226" to DEFAULT_AIRPLAY_PORT, parseIpAndPort("192.168.4.226:"))
        assertEquals("192.168.4.226" to DEFAULT_AIRPLAY_PORT, parseIpAndPort("192.168.4.226:abc"))
        assertEquals("" to DEFAULT_AIRPLAY_PORT, parseIpAndPort(""))
    }

    @Test
    fun formatsAnIpv6HostWithBracketsSoTheColonsAreNotAPort() {
        assertEquals(
            "[2001:861:3284:b490:e484:9f59:98fa:fd6]:5000",
            formatReceiverAddress("2001:861:3284:b490:e484:9f59:98fa:fd6", 5000),
        )
        assertEquals("192.168.4.226:5000", formatReceiverAddress("192.168.4.226", 5000))
        assertEquals("[fe80::1]:7000", formatReceiverAddress("fe80::1", 7000))
    }

    @Test
    fun formattingThenParsingRoundTripsAnIpv6Address() {
        val host = "2001:861:3284:b490:e484:9f59:98fa:fd6"
        val formatted = formatReceiverAddress(host, 5000)
        assertEquals(host to 5000, parseIpAndPort(formatted))
    }
}

package com.egron.lampan

import com.egron.lampan.raop.AirPlayDevice

/** Default RTSP port used when an address carries no explicit port. */
internal const val DEFAULT_AIRPLAY_PORT = 7000

/**
 * Splits a receiver address into host and port.
 *
 * Accepts bare IPv4 ("192.168.1.1"), IPv4 with port, bracketed IPv6
 * ("[fe80::1]:7000" or bare "[fe80::1]"), and bare IPv6 with a trailing
 * port after the closing bracket. A bare IPv6 address without brackets is
 * returned whole, since its own colons make an unescaped port ambiguous.
 */
internal fun parseIpAndPort(rawIp: String): Pair<String, Int> {
    val trimmed = rawIp.trim()
    if (trimmed.isEmpty()) return "" to DEFAULT_AIRPLAY_PORT

    // Bracketed IPv6: the colon after "]" is the only port separator.
    if (trimmed.startsWith("[")) {
        val closing = trimmed.indexOf(']')
        if (closing > 0) {
            val host = trimmed.substring(1, closing)
            val rest = trimmed.substring(closing + 1).trim()
            val port = rest.removePrefix(":").trim().toIntOrNull()
            return host to (port ?: DEFAULT_AIRPLAY_PORT)
        }
        return trimmed to DEFAULT_AIRPLAY_PORT
    }

    val parts = trimmed.split(":")
    return when {
        // A host:port pair. Only IPv4 and hostnames can be unambiguous here,
        // because a bare IPv6 address uses colons of its own.
        parts.size == 2 -> parts[0].trim() to (parts[1].trim().toIntOrNull() ?: DEFAULT_AIRPLAY_PORT)
        // Anything else is treated as a bare host: an IPv6 address, or a
        // malformed value the caller should hand to the platform as-is.
        else -> trimmed to DEFAULT_AIRPLAY_PORT
    }
}

/**
 * Formats a host and port as the "host:port" string receivers are stored and
 * connected with. An IPv6 host is bracketed, because its own colons otherwise
 * read as a port separator — the value that used to be stored as an unusable
 * "2001:861:...:fd6:5000".
 */
internal fun formatReceiverAddress(host: String, port: Int): String {
    val trimmed = host.trim()
    return if (trimmed.contains(':')) "[$trimmed]:$port" else "$trimmed:$port"
}

/** Formats an [AirPlayDevice] with one of its ports. */
internal fun formatReceiverAddress(device: AirPlayDevice, port: Int): String =
    formatReceiverAddress(device.ip, port)


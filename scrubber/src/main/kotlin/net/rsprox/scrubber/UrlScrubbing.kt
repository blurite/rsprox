package net.rsprox.scrubber

import java.net.URI

internal fun scrubUrl(value: String): String {
    return try {
        val uri = URI(value)
        if (uri.scheme?.lowercase() !in setOf("http", "https") || uri.host == null || uri.rawUserInfo != null) {
            ""
        } else {
            URI(uri.scheme, null, uri.host, uri.port, null, null, null).toASCIIString()
        }
    } catch (_: IllegalArgumentException) {
        ""
    } catch (_: java.net.URISyntaxException) {
        ""
    }
}

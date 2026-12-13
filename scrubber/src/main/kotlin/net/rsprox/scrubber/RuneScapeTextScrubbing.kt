package net.rsprox.scrubber

import net.rsprox.protocol.rs3.game.outgoing.model.debug.DbFilterDebug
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

internal fun RecordingAliases.runeScapeDebugFilter(filter: DbFilterDebug.Filter): DbFilterDebug.Filter {
    return when (filter) {
        is DbFilterDebug.Filter.CompareRows -> filter.copy(value = runeScapeDebugValue(filter.value))
        is DbFilterDebug.Filter.Unary -> filter.copy(child = runeScapeDebugFilter(filter.child))
        is DbFilterDebug.Filter.Compound ->
            filter.copy(
                first = filter.first.map(::runeScapeDebugFilter),
                second = filter.second.map(::runeScapeDebugFilter),
            )
        is DbFilterDebug.Filter.CompareField -> filter.copy(value = runeScapeDebugValue(filter.value))
        is DbFilterDebug.Filter.ValueSet -> filter.copy(values = filter.values.map(::runeScapeDebugValue))
        is DbFilterDebug.Filter.Text -> filter.copy(text = filter.text?.let(::playerMentions))
        is DbFilterDebug.Filter.CompareFieldInteger -> filter
    }
}

private fun RecordingAliases.runeScapeDebugValue(value: DbFilterDebug.Value): DbFilterDebug.Value {
    return if (value is DbFilterDebug.Value.StringValue) {
        value.copy(value = playerMentions(value.value))
    } else {
        value
    }
}

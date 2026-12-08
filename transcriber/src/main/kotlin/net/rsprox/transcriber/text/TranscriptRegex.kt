package net.rsprox.transcriber.text

import net.rsprox.shared.filters.RegexFilter
import net.rsprox.shared.property.PropertyTreeFormatter
import net.rsprox.shared.property.RootProperty

internal fun RootProperty.isRegexSkipped(
    filters: List<RegexFilter>,
    formatter: PropertyTreeFormatter,
): Boolean {
    val name = prot.lowercase()
    val matchingFilters = filters.filter { it.protName == name }
    if (matchingFilters.isEmpty()) return false

    val lines = formatter.format(this)
    val combined by lazy { lines.joinToString(separator = System.lineSeparator()) }
    return matchingFilters.any { filter ->
        if (filter.perLine) {
            lines.any(filter.regex::containsMatchIn)
        } else {
            filter.regex.containsMatchIn(combined)
        }
    }
}

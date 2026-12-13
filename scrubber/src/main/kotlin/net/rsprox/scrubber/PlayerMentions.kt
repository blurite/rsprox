package net.rsprox.scrubber

private val textToken =
    Regex(
        "</?(?:col|shad|str|u)(?:=[^<>]*)?>|<(?:img=[0-9]+|lt|gt|br)>|[\\p{L}\\p{M}\\p{N}]+",
        RegexOption.IGNORE_CASE,
    )

internal fun replacePlayerMentions(
    text: String,
    longestName: Int,
    aliasFor: (String) -> String?,
): String {
    if (longestName == 0) {
        return text
    }

    val tokens = textToken.findAll(text).map { token -> token.range }.toList()
    var result: StringBuilder? = null
    var copiedThrough = 0
    var start = 0
    while (start < tokens.size) {
        val first = tokens[start].first
        if (text[first] == '<') {
            start++
            continue
        }

        var bestAlias: String? = null
        var bestEnd = start
        for (end in start..<tokens.size) {
            val last = tokens[end].last
            if (last - first + 1 > longestName || text[tokens[end].first] == '<') {
                break
            }
            if (end > start && !hasOnlyNameSeparators(text, tokens[end - 1].last + 1, tokens[end].first)) {
                break
            }
            val alias = aliasFor(text.substring(first, last + 1))
            if (alias != null) {
                bestAlias = alias
                bestEnd = end
            }
        }

        if (bestAlias != null) {
            val builder = result ?: StringBuilder(text.length)
            builder.append(text, copiedThrough, first)
            builder.append(bestAlias)
            result = builder
            copiedThrough = tokens[bestEnd].last + 1
            start = bestEnd + 1
        } else {
            start++
        }
    }
    return result?.append(text, copiedThrough, text.length)?.toString() ?: text
}

private fun hasOnlyNameSeparators(
    text: String,
    from: Int,
    to: Int,
): Boolean {
    for (index in from..<to) {
        when (text[index]) {
            ' ', '_', '-', '\u00a0' -> Unit
            else -> return false
        }
    }
    return true
}

package net.rsprox.transcriber.text

import net.rsprox.shared.property.Property
import net.rsprox.shared.property.RootProperty

internal typealias TranscriptOriginRecorder = (row: Property, source: Any) -> Unit

/** Identifies the same captured row across projections, including moved zone and varbit rows. */
public class TranscriptRowKey internal constructor(
    private val source: Any,
) {
    override fun equals(other: Any?): Boolean {
        if (other !is TranscriptRowKey) return false
        return source === other.source || (source is BuildAreaRowOrigin && source == other.source)
    }

    override fun hashCode(): Int {
        return if (source is BuildAreaRowOrigin) source.hashCode() else System.identityHashCode(source)
    }
}

public class RetainedTranscriptView internal constructor(
    public val rows: List<RootProperty>,
    private val keys: Map<Property, TranscriptRowKey>,
    private val visibleBeforeReveal: Set<TranscriptRowKey>?,
) {
    public fun rowKey(property: Property): TranscriptRowKey? {
        return keys[property]
    }

    public fun wasFiltered(property: Property): Boolean {
        return visibleBeforeReveal != null && keys[property]?.let { it !in visibleBeforeReveal } == true
    }
}

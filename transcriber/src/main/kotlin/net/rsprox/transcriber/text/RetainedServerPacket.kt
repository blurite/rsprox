package net.rsprox.transcriber.text

import net.rsprox.shared.property.ChildProperty
import net.rsprox.shared.property.RootProperty

/** Values captured while processing a packet, before its transcript rows are chosen. */
internal sealed interface RetainedServerPacket {
    val protocol: String
}

internal fun transcriptRoot(
    protocol: String,
    build: RootProperty.() -> Unit,
): RootProperty {
    return object : RootProperty {
        override val prot: String = protocol
        override val children: MutableList<ChildProperty<*>> = mutableListOf()
    }.apply(build)
}

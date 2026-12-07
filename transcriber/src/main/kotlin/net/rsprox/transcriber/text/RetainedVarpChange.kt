package net.rsprox.transcriber.text

import net.rsprox.shared.property.Property
import net.rsprox.shared.property.RootProperty
import net.rsprox.shared.property.group
import net.rsprox.shared.property.int
import net.rsprox.shared.property.varbit
import net.rsprox.shared.property.varp

internal class RetainedVarpChange(
    override val protocol: String,
    val id: Int,
    val oldValue: Int,
    val newValue: Int,
    varbits: List<VarbitChange>,
    val remainingBits: Int,
) : RetainedServerPacket {
    val varbits: List<VarbitChange> = varbits.toList()

    fun visibleRow(
        visibleVarbits: List<VarbitChange>,
        recordOrigin: TranscriptOriginRecorder? = null,
    ): RootProperty {
        return transcriptRoot(protocol) {
            varp("id", id)
            int("old", oldValue)
            int("new", newValue)
            for (change in visibleVarbits) {
                val child = group("VARBIT") { change.writeTo(this) }
                recordOrigin?.invoke(child, change)
            }
        }.also { recordOrigin?.invoke(it, this) }
    }
}

internal data class VarbitChange(
    val id: Int,
    val oldValue: Int,
    val newValue: Int,
) {
    fun visibleRow(recordOrigin: TranscriptOriginRecorder? = null): RootProperty {
        return transcriptRoot("VARBIT") { writeTo(this) }.also { recordOrigin?.invoke(it, this) }
    }

    fun writeTo(property: Property) {
        property.varbit("id", id)
        property.int("old", oldValue)
        property.int("new", newValue)
    }
}

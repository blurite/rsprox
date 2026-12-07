package net.rsprox.transcriber.text

import net.rsprox.shared.filters.PropertyFilter
import net.rsprox.shared.property.Property
import net.rsprox.shared.property.RootProperty
import net.rsprox.shared.property.group

internal class RetainedZoneUpdate(
    override val protocol: String,
    private val headerFields: RetainedPropertyFields,
    submessages: List<EnclosedZoneSubmessage>,
) : RetainedServerPacket {
    val submessages: List<EnclosedZoneSubmessage> = submessages.toList()

    fun visibleRow(visibleSubmessages: List<EnclosedZoneSubmessage>): RootProperty {
        return transcriptRoot(protocol) {
            headerFields.writeTo(this)
            for (submessage in visibleSubmessages) {
                group(submessage.protocol) { submessage.writeTo(this) }
            }
        }
    }
}

internal class EnclosedZoneSubmessage(
    val protocol: String,
    val ordinal: Int,
    val filter: PropertyFilter,
    build: Property.() -> Unit,
) {
    private val fields = RetainedPropertyFields(build = build)

    fun writeTo(target: Property) {
        fields.writeTo(target)
    }

    fun visibleRow(): RootProperty {
        return transcriptRoot(protocol) { writeTo(this) }
    }
}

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

    fun historyWeight(): Long {
        return headerFields.historyWeight() + submessages.sumOf { 1L + it.historyWeight() }
    }

    fun visibleRow(
        visibleSubmessages: List<EnclosedZoneSubmessage>,
        recordOrigin: TranscriptOriginRecorder? = null,
    ): RootProperty {
        return transcriptRoot(protocol) {
            headerFields.writeTo(this, recordOrigin)
            for (submessage in visibleSubmessages) {
                val child = group(submessage.protocol) { submessage.writeTo(this, recordOrigin) }
                recordOrigin?.invoke(child, submessage)
            }
        }.also { recordOrigin?.invoke(it, this) }
    }
}

internal class EnclosedZoneSubmessage(
    val protocol: String,
    val ordinal: Int,
    val filter: PropertyFilter,
    build: Property.() -> Unit,
) {
    private val fields = RetainedPropertyFields(build = build)

    fun historyWeight(): Long {
        return fields.historyWeight()
    }

    fun writeTo(
        target: Property,
        recordOrigin: TranscriptOriginRecorder?,
    ) {
        fields.writeTo(target, recordOrigin)
    }

    fun visibleRow(recordOrigin: TranscriptOriginRecorder? = null): RootProperty {
        return transcriptRoot(protocol) { writeTo(this, recordOrigin) }.also { recordOrigin?.invoke(it, this) }
    }
}

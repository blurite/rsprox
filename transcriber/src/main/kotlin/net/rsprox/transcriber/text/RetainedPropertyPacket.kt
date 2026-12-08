package net.rsprox.transcriber.text

import net.rsprox.shared.filters.PropertyFilter
import net.rsprox.shared.filters.PropertyFilterSet
import net.rsprox.shared.property.ChildProperty
import net.rsprox.shared.property.Property
import net.rsprox.shared.property.RootProperty
import net.rsprox.shared.settings.Setting

/** An ordinary packet with typed properties. */
internal class RetainedPropertyPacket(
    override val protocol: String,
    val filter: PropertyFilter?,
    rules: Map<ChildProperty<*>, (PropertyFilterSet) -> Boolean> = emptyMap(),
    val hideEmpty: Setting? = null,
    val otherPlayerUpdates: Set<ChildProperty<*>> = emptySet(),
    build: Property.() -> Unit,
) : RetainedServerPacket {
    val fields: RetainedPropertyFields = RetainedPropertyFields(rules, build)

    fun visibleRow(visibleFields: List<ChildProperty<*>>): RootProperty {
        return transcriptRoot(protocol) { children.addAll(visibleFields) }
    }
}

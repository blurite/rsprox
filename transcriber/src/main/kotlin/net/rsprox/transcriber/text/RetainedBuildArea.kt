package net.rsprox.transcriber.text

import net.rsprox.shared.property.ChildProperty
import net.rsprox.shared.property.Property
import net.rsprox.shared.property.group
import net.rsprox.shared.property.regular.GroupProperty

internal class RetainedBuildArea(
    zoneWeight: Long,
    private val writeZones: Property.(Boolean) -> Unit,
) : ChildProperty<Unit> {
    override val propertyName: String = "BUILD_AREA"
    override val value: Unit = Unit
    override val type: Class<Unit> = Unit::class.java
    override val children: MutableList<ChildProperty<*>> = mutableListOf()
    val historyWeight: Long = 1L + zoneWeight

    fun visibleProperty(
        collapse: Boolean,
        recordOrigin: TranscriptOriginRecorder?,
    ): GroupProperty {
        val group = GroupProperty(propertyName)
        group.writeZones(collapse)
        if (recordOrigin != null) {
            recordOrigin(group, this)
            var ordinal = 0

            fun recordGroups(property: Property) {
                for (child in property.children) {
                    if (child is GroupProperty) {
                        recordOrigin(child, BuildAreaRowOrigin(this, collapse, ordinal++))
                        recordGroups(child)
                    }
                }
            }
            recordGroups(group)
        }
        return group
    }
}

internal data class BuildAreaRowOrigin(
    val area: RetainedBuildArea,
    val collapsed: Boolean,
    val ordinal: Int,
)

internal fun Property.appendInstanceBuildArea(
    retaining: Boolean,
    collapse: Boolean,
    zoneWeight: Long,
    writeZones: Property.(Boolean) -> Unit,
) {
    if (retaining) {
        child(RetainedBuildArea(zoneWeight, writeZones))
    } else {
        group("BUILD_AREA") { writeZones(collapse) }
    }
}

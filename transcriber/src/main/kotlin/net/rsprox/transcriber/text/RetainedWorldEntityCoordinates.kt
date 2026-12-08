package net.rsprox.transcriber.text

import net.rsprox.protocol.common.CoordFine
import net.rsprox.protocol.common.CoordGrid
import net.rsprox.shared.property.ChildProperty
import net.rsprox.shared.property.Property
import net.rsprox.shared.property.coordGridProperty
import net.rsprox.shared.property.decimalCoordGridProperty
import net.rsprox.shared.property.filteredInt
import net.rsprox.shared.property.int
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSet

internal class RetainedWorldEntityCoordinates(
    val grid: InstanceCoordinate?,
    override val value: CoordFine,
) : ChildProperty<CoordFine> {
    override val propertyName: String = "newcoord"
    override val type: Class<CoordFine> = CoordFine::class.java
    override val children: MutableList<ChildProperty<*>> = mutableListOf()

    fun writeTo(
        target: MutableList<ChildProperty<*>>,
        settings: SettingSet,
    ) {
        val property =
            object : Property {
                override val children: MutableList<ChildProperty<*>> = target
            }
        property.appendWorldEntityCoordinates(
            grid?.visible(settings),
            value,
            settings.useDecimalWorldEntityCoordinates(),
        )
    }
}

internal fun SettingSet.useDecimalWorldEntityCoordinates(): Boolean {
    return this[Setting.WORLDENTITY_INFO_DECIMAL_COORDS] && !this[Setting.CONVERT_COORD_TO_JAGCOORD]
}

internal fun Property.appendWorldEntityCoordinates(
    grid: CoordGrid?,
    fine: CoordFine,
    decimal: Boolean,
) {
    val fineX = fine.x and 0x7F
    val fineZ = fine.z and 0x7F
    if (grid != null) {
        if (decimal) {
            decimalCoordGridProperty(grid.level, grid.x, grid.z, fineX, fineZ, "newcoord")
        } else {
            coordGridProperty(grid.level, grid.x, grid.z, "newcoord")
        }
    }
    if (!decimal) int("finex", fineX)
    filteredInt("finey", fine.y, 0)
    if (!decimal) int("finez", fineZ)
}

package net.rsprox.transcriber.text

import net.rsprox.protocol.common.CoordGrid
import net.rsprox.shared.property.ChildProperty
import net.rsprox.shared.property.Property
import net.rsprox.shared.property.coordGridProperty
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSet

/** The coordinate before and after mapping against the instance active at capture time. */
internal class InstanceCoordinate(
    val original: CoordGrid,
    val mapped: CoordGrid?,
    val requiresCollapsedZones: Boolean = false,
) {
    fun visible(settings: SettingSet): CoordGrid {
        return if (mapped != null &&
            settings[Setting.TRANSLATE_INSTANCED_COORDS] &&
            (!requiresCollapsedZones || settings[Setting.COLLAPSE_INSTANCE_ZONES])
        ) {
            mapped
        } else {
            original
        }
    }

    fun offset(
        dx: Int,
        dz: Int,
    ): InstanceCoordinate {
        val original = CoordGrid(original.level, original.x + dx, original.z + dz)
        val mapped = mapped?.let { CoordGrid(it.level, it.x + dx, it.z + dz) }
        return InstanceCoordinate(original, mapped, requiresCollapsedZones)
    }
}

internal fun Property.appendInstanceCoordGrid(
    coordinate: InstanceCoordinate,
    settings: SettingSet,
    retaining: Boolean,
    name: String,
): ChildProperty<*> {
    return appendInstanceCoordinate(coordinate, settings, retaining) { coord ->
        coordGridProperty(coord.level, coord.x, coord.z, name)
    }
}

internal inline fun Property.appendInstanceCoordinate(
    coordinate: InstanceCoordinate,
    settings: SettingSet,
    retaining: Boolean,
    build: Property.(CoordGrid) -> ChildProperty<*>,
): ChildProperty<*> {
    val mapped = coordinate.mapped
    if (!retaining || mapped == null || mapped == coordinate.original) return build(coordinate.visible(settings))
    val originalProperty = build(coordinate.original)
    val mappedProperty = build(mapped)
    return retainCoordinateVariants(originalProperty, mappedProperty, coordinate.requiresCollapsedZones)
}

internal fun Property.retainCoordinateVariants(
    originalProperty: ChildProperty<*>,
    mappedProperty: ChildProperty<*>,
    requiresCollapsedZones: Boolean = false,
): ChildProperty<*> {
    children.removeAt(children.lastIndex)
    val otherSetting = if (requiresCollapsedZones) Setting.COLLAPSE_INSTANCE_ZONES else null
    val retained =
        RetainedSettingProperty(Setting.TRANSLATE_INSTANCED_COORDS, mappedProperty, originalProperty, otherSetting)
    children[children.lastIndex] = retained
    return retained
}

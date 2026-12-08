package net.rsprox.transcriber.rs3.text

import net.rsprox.protocol.common.CoordGrid
import net.rsprox.shared.property.ChildProperty
import net.rsprox.shared.property.Property
import net.rsprox.shared.property.coordGridProperty
import net.rsprox.shared.property.decimalCoordGridProperty
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingSetStore
import net.rsprox.transcriber.rs3.state.Rs3SessionState
import net.rsprox.transcriber.text.InstanceCoordinate
import net.rsprox.transcriber.text.appendInstanceCoordGrid
import net.rsprox.transcriber.text.retainCoordinateVariants

/** Captures the mapping against the current scene. Tracked coordinates stay in instance space. */
internal class Rs3CoordinateProperties(
    private val state: Rs3SessionState,
    private val settingSetStore: SettingSetStore,
) {
    fun capture(coord: CoordGrid): InstanceCoordinate {
        val mapped = if (shouldResolveMapping()) state.getActiveWorld().instanceCoord(coord) else null
        return InstanceCoordinate(coord, mapped)
    }

    private fun shouldResolveMapping(): Boolean {
        return state.retainedTranscript.enabled || settingSetStore.getActive()[Setting.TRANSLATE_INSTANCED_COORDS]
    }

    fun append(
        property: Property,
        name: String,
        coord: CoordGrid,
    ): ChildProperty<*> {
        return property.appendInstanceCoordGrid(
            capture(coord),
            settingSetStore.getActive(),
            state.retainedTranscript.enabled,
            name,
        )
    }

    fun append(
        property: Property,
        level: Int,
        x: Int,
        z: Int,
        name: String = "coord",
    ): ChildProperty<*> {
        if (level !in 0..3 || x !in 0..16383 || z !in 0..16383) {
            return property.coordGridProperty(level, x, z, name)
        }
        return append(property, name, CoordGrid(level, x, z))
    }

    fun appendFine(
        property: Property,
        level: Int,
        x: Int,
        z: Int,
        fineX: Int,
        fineZ: Int,
        name: String,
    ): ChildProperty<*> {
        // Shared transcript fractions use 128 units per tile, not native RS3's 512.
        val mapped =
            if (shouldResolveMapping()) {
                state.getActiveWorld().instanceFineCoord(level, x * 128 + fineX, z * 128 + fineZ, 128)
            } else {
                null
            }
        if (mapped == null) return property.decimalCoordGridProperty(level, x, z, fineX, fineZ, name)
        val original =
            if (state.retainedTranscript.enabled) {
                property.decimalCoordGridProperty(
                    level,
                    x,
                    z,
                    fineX,
                    fineZ,
                    name,
                )
            } else {
                null
            }
        val translated =
            property.decimalCoordGridProperty(
                mapped.level,
                mapped.x / 128,
                mapped.z / 128,
                mapped.x % 128,
                mapped.z % 128,
                name,
            )
        return if (original == null) {
            translated
        } else {
            property.retainCoordinateVariants(original, translated)
        }
    }
}

package net.rsprox.transcriber.text

import net.rsprox.protocol.game.outgoing.model.map.util.BuildArea
import net.rsprox.protocol.game.outgoing.model.map.util.RebuildRegionZone
import net.rsprox.shared.property.Property
import net.rsprox.shared.property.filteredInt
import net.rsprox.shared.property.group
import net.rsprox.shared.property.int
import net.rsprox.shared.property.zoneCoordGrid

/** Copies zone records out of the mutable map used by the session tracker. */
internal class OsrsBuildArea(
    source: BuildArea,
    private val baseZoneX: Int,
    private val baseZoneZ: Int,
    width: Int,
    length: Int,
    private val showFirstBitOnIndividualZones: Boolean,
) {
    private val planes =
        List(4) { level ->
            val zones =
                buildList {
                    for (x in 0..<width) {
                        for (z in 0..<length) {
                            val template = source[level, x, z]
                            if (template.mapsquareId != 32767) add(Zone(x, z, template))
                        }
                    }
                }
            val rectangle = source.calculateSimpleBlockOrNull(level)
            val corner = rectangle?.let { source[level, it.minX, it.minZ] }
            Plane(zones, rectangle, corner)
        }

    val expandedZoneCount: Int = planes.sumOf { it.zones.size }

    fun mapsquares(): Set<Int> {
        return buildSet {
            for (plane in planes) {
                for (zone in plane.zones) add(zone.template.mapsquareId)
            }
        }
    }

    fun writeZones(
        target: Property,
        collapse: Boolean,
    ) {
        for ((level, plane) in planes.withIndex()) {
            val rectangle = plane.rectangle
            val corner = plane.corner
            if (collapse && rectangle != null && corner != null) {
                target.group {
                    zoneCoordGrid(corner.level, corner.zoneX shl 3, corner.zoneZ shl 3, "minsource")
                    zoneCoordGrid(
                        level,
                        (baseZoneX + rectangle.minX) shl 3,
                        (baseZoneZ + rectangle.minZ) shl 3,
                        "mindest",
                    )
                    int("widthinzones", rectangle.maxX - rectangle.minX + 1)
                    int("lengthinzones", rectangle.maxZ - rectangle.minZ + 1)
                    int("rotation", corner.rotation)
                    filteredInt("firstbit", corner.packed and 1, 0)
                }
            } else {
                for (zone in plane.zones) {
                    target.group {
                        val template = zone.template
                        zoneCoordGrid(template.level, template.zoneX shl 3, template.zoneZ shl 3, "source")
                        zoneCoordGrid(level, (baseZoneX + zone.x) shl 3, (baseZoneZ + zone.z) shl 3, "dest")
                        int("rotation", template.rotation)
                        if (showFirstBitOnIndividualZones) filteredInt("firstbit", template.packed and 1, 0)
                    }
                }
            }
        }
    }

    private data class Zone(
        val x: Int,
        val z: Int,
        val template: RebuildRegionZone,
    )

    private data class Plane(
        val zones: List<Zone>,
        val rectangle: BuildArea.SimpleBlock?,
        val corner: RebuildRegionZone?,
    )
}

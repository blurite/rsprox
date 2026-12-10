package net.rsprox.protocol.rs3.game.outgoing.model.interfaces

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public class IfOpenSubActiveLoc(
    public val destinationCombinedId: CombinedId,
    public val locId: Int,
    public val interfaceId: Int,
    public val layer: Int,
    public val shape: Int,
    public val rotation: Int,
    public val coord: Int,
    public val extra1: Int?,
    public val extra2: Int?,
    public val extra3: Int?,
    public val extra4: Int?,
    public val reserved: List<Int> = emptyList(),
) : IncomingServerGameMessage {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as IfOpenSubActiveLoc

        if (destinationCombinedId != other.destinationCombinedId) return false
        if (locId != other.locId) return false
        if (interfaceId != other.interfaceId) return false
        if (layer != other.layer) return false
        if (shape != other.shape) return false
        if (rotation != other.rotation) return false
        if (coord != other.coord) return false
        if (extra1 != other.extra1) return false
        if (extra2 != other.extra2) return false
        if (extra3 != other.extra3) return false
        if (extra4 != other.extra4) return false

        if (reserved != other.reserved) return false

        return true
    }

    override fun hashCode(): Int {
        var result = destinationCombinedId.hashCode()
        result = 31 * result + locId
        result = 31 * result + interfaceId
        result = 31 * result + layer
        result = 31 * result + shape
        result = 31 * result + rotation
        result = 31 * result + coord
        result = 31 * result + (extra1 ?: 0)
        result = 31 * result + (extra2 ?: 0)
        result = 31 * result + (extra3 ?: 0)
        result = 31 * result + (extra4 ?: 0)
        result = 31 * result + reserved.hashCode()
        return result
    }

    override fun toString(): String {
        return "IfOpenSubActiveLoc(destinationCombinedId=$destinationCombinedId, " +
            "locId=$locId, interfaceId=$interfaceId, " +
            "layer=$layer, shape=$shape, rotation=$rotation, coord=$coord, " +
            "extra1=$extra1, extra2=$extra2, extra3=$extra3, extra4=$extra4, reserved=$reserved)"
    }
}

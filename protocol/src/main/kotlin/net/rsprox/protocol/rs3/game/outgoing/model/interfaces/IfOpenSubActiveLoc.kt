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
    public val xtea0: Int?,
    public val xtea1: Int?,
    public val xtea2: Int?,
    public val xtea3: Int?,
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
        if (xtea0 != other.xtea0) return false
        if (xtea1 != other.xtea1) return false
        if (xtea2 != other.xtea2) return false
        if (xtea3 != other.xtea3) return false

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
        result = 31 * result + (xtea0 ?: 0)
        result = 31 * result + (xtea1 ?: 0)
        result = 31 * result + (xtea2 ?: 0)
        result = 31 * result + (xtea3 ?: 0)
        result = 31 * result + reserved.hashCode()
        return result
    }

    override fun toString(): String {
        return "IfOpenSubActiveLoc(destinationCombinedId=$destinationCombinedId, " +
            "locId=$locId, interfaceId=$interfaceId, " +
            "layer=$layer, shape=$shape, rotation=$rotation, coord=$coord, " +
            "xtea0=$xtea0, xtea1=$xtea1, xtea2=$xtea2, xtea3=$xtea3, reserved=$reserved)"
    }
}

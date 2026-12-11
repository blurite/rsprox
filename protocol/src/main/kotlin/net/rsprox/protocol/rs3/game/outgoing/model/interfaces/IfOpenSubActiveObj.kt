package net.rsprox.protocol.rs3.game.outgoing.model.interfaces

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public class IfOpenSubActiveObj(
    public val destinationCombinedId: CombinedId,
    public val interfaceId: Int,
    public val objId: Int,
    public val layer: Int,
    public val coord: Int,
    public val xtea0: Int?,
    public val xtea1: Int?,
    public val xtea2: Int?,
    public val xtea3: Int?,
    // Raw bytes retained where the revision leaves the XTEA fields unread.
    public val reserved: List<Int> = emptyList(),
) : IncomingServerGameMessage {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as IfOpenSubActiveObj

        if (destinationCombinedId != other.destinationCombinedId) return false
        if (interfaceId != other.interfaceId) return false
        if (objId != other.objId) return false
        if (layer != other.layer) return false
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
        result = 31 * result + interfaceId
        result = 31 * result + objId
        result = 31 * result + layer
        result = 31 * result + coord
        result = 31 * result + (xtea0 ?: 0)
        result = 31 * result + (xtea1 ?: 0)
        result = 31 * result + (xtea2 ?: 0)
        result = 31 * result + (xtea3 ?: 0)
        result = 31 * result + reserved.hashCode()
        return result
    }

    override fun toString(): String {
        return "IfOpenSubActiveObj(destinationCombinedId=$destinationCombinedId, " +
            "interfaceId=$interfaceId, objId=$objId, " +
            "layer=$layer, coord=$coord, xtea0=$xtea0, xtea1=$xtea1, xtea2=$xtea2, " +
            "xtea3=$xtea3, reserved=$reserved)"
    }
}

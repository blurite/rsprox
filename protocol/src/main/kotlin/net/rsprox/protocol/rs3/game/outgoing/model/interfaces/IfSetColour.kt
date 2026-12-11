package net.rsprox.protocol.rs3.game.outgoing.model.interfaces

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public class IfSetColour(
    public val combinedId: CombinedId,
    public val packedColor: Int,
) : IncomingServerGameMessage {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as IfSetColour

        if (combinedId != other.combinedId) return false
        if (packedColor != other.packedColor) return false

        return true
    }

    override fun hashCode(): Int {
        var result = combinedId.hashCode()
        result = 31 * result + packedColor
        return result
    }

    override fun toString(): String {
        return "IfSetColour(combinedId=$combinedId, packedColor=$packedColor)"
    }
}

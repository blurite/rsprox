package net.rsprox.protocol.rs3.game.outgoing.model.interfaces

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public class IfSetEvents(
    public val combinedId: CombinedId,
    public val fromSlot: Int,
    public val toSlot: Int,
    public val settings: Int,
) : IncomingServerGameMessage {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as IfSetEvents

        if (combinedId != other.combinedId) return false
        if (fromSlot != other.fromSlot) return false
        if (toSlot != other.toSlot) return false
        if (settings != other.settings) return false

        return true
    }

    override fun hashCode(): Int {
        var result = combinedId.hashCode()
        result = 31 * result + fromSlot
        result = 31 * result + toSlot
        result = 31 * result + settings
        return result
    }

    override fun toString(): String {
        return "IfSetEvents(combinedId=$combinedId, fromSlot=$fromSlot, toSlot=$toSlot, settings=$settings)"
    }
}

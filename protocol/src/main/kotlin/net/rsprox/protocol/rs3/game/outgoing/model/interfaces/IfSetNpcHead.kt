package net.rsprox.protocol.rs3.game.outgoing.model.interfaces

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public class IfSetNpcHead(
    public val combinedId: CombinedId,
    public val npcId: Int,
) : IncomingServerGameMessage {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as IfSetNpcHead

        if (combinedId != other.combinedId) return false
        if (npcId != other.npcId) return false

        return true
    }

    override fun hashCode(): Int {
        var result = combinedId.hashCode()
        result = 31 * result + npcId
        return result
    }

    override fun toString(): String {
        return "IfSetNpcHead(combinedId=$combinedId, npcId=$npcId)"
    }
}

package net.rsprox.protocol.rs3.game.outgoing.model.interfaces

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public class IfSetPlayerModelSnapshot(
    public val combinedId: CombinedId,
    public val snapshotSlot: Int,
) : IncomingServerGameMessage {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as IfSetPlayerModelSnapshot

        if (combinedId != other.combinedId) return false
        if (snapshotSlot != other.snapshotSlot) return false

        return true
    }

    override fun hashCode(): Int {
        var result = combinedId.hashCode()
        result = 31 * result + snapshotSlot
        return result
    }

    override fun toString(): String {
        return "IfSetPlayerModelSnapshot(combinedId=$combinedId, snapshotSlot=$snapshotSlot)"
    }
}

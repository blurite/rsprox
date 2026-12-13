package net.rsprox.protocol.game.outgoing.model.info.worldentityinfo

import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public interface WorldEntityInfoMessage : IncomingServerGameMessage {
    public val updates: Map<Int, WorldEntityUpdateType>

    /** Commands for previously visible slots, in their original order. */
    public val retained: List<WorldEntityMovement>

    /** Indices added after the retained slots, in the order sent by the server. */
    public val additionOrder: List<Int>
}

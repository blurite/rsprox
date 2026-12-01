package net.rsprox.protocol.game.outgoing.model.info.worldentityinfo

import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public interface WorldEntityInfoMessage : IncomingServerGameMessage {
    public val updates: Map<Int, WorldEntityUpdateType>
}

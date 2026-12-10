package net.rsprox.protocol.rs3.game.outgoing.model.interfaces

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public data class IfSetRecol(
    public val index: Int,
    public val combinedId: CombinedId,
    public val destination: Int,
    public val source: Int,
) : IncomingServerGameMessage

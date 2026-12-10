package net.rsprox.protocol.rs3.game.outgoing.model.interfaces

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public data class IfSetPlayerHeadOther(
    public val secondaryModelId: Int,
    public val combinedId: CombinedId,
    public val playerIndex: Int,
) : IncomingServerGameMessage

package net.rsprox.protocol.rs3.game.outgoing.model.interfaces

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public data class IfSetPlayerHeadIgnoreWorn(
    public val appearanceId: Int,
    public val playerIndex: Int,
    public val combinedId: CombinedId,
) : IncomingServerGameMessage

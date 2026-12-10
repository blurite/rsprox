package net.rsprox.protocol.rs3.game.outgoing.model.interfaces

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public data class IfSetHttpImage(
    public val combinedId: CombinedId,
    public val imageId: Int,
) : IncomingServerGameMessage

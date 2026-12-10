package net.rsprox.protocol.rs3.game.outgoing.model.interfaces

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public data class IfSetClickMask(
    public val enabled: Boolean,
    public val combinedId: CombinedId,
) : IncomingServerGameMessage

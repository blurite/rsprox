package net.rsprox.protocol.rs3.game.outgoing.model.interfaces

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public data class IfOpenSubActivePlayer(
    public val xtea0: Int?,
    public val xtea1: Int?,
    public val playerIndex: Int,
    public val destinationCombinedId: CombinedId,
    public val xtea2: Int?,
    public val xtea3: Int?,
    public val interfaceId: Int,
    public val layer: Int,
    // Raw bytes retained where the revision leaves the XTEA fields unread.
    public val reserved: List<Int> = emptyList(),
) : IncomingServerGameMessage

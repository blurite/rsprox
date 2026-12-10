package net.rsprox.protocol.rs3.game.outgoing.model.interfaces

import net.rsprot.protocol.util.CombinedId
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public data class IfOpenSub(
    public val destinationCombinedId: CombinedId,
    public val childId: Int,
    public val layer: Int,
    public val xtea0: Int? = null,
    public val xtea1: Int? = null,
    public val xtea2: Int? = null,
    public val xtea3: Int? = null,
    // Raw bytes retained where the revision leaves the XTEA fields unread.
    public val reserved: List<Int> = emptyList(),
) : IncomingServerGameMessage

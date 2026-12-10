package net.rsprox.protocol.rs3.game.outgoing.model.interfaces

import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public data class IfOpenTop(
    public val interfaceId: Int,
    public val xtea0: Int? = null,
    public val xtea1: Int? = null,
    public val xtea2: Int? = null,
    public val unused: Int? = null,
    public val xtea3: Int? = null,
    // Raw bytes retained where the revision leaves the XTEA fields unread.
    public val reserved: List<Int> = emptyList(),
) : IncomingServerGameMessage

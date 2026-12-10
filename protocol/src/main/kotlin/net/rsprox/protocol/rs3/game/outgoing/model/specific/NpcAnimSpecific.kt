package net.rsprox.protocol.rs3.game.outgoing.model.specific

import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public data class NpcAnimSpecific(
    public val stationary: Int,
    public val crawl: Int,
    public val walk: Int,
    public val run: Int,
    public val delay: Int,
    public val npc: Int,
) : IncomingServerGameMessage

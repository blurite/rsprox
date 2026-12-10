package net.rsprox.protocol.rs3.game.outgoing.model.specific

import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

/** Replaces the local player's four movement-dependent sequence alternatives. */
public data class PlayerAnimSpecific(
    public val delay: Int,
    public val stationary: Int,
    public val crawl: Int,
    public val walk: Int,
    public val run: Int,
) : IncomingServerGameMessage

package net.rsprox.protocol.rs3.game.outgoing.model.selection

import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

/** Both packed coordinates, the ID and flags are transmitted even when selection is disabled. */
public data class LocSelectConfigure(
    public val id: Int,
    public val enabled: Boolean,
    public val minimumCoordinate: Int,
    public val flags: Int,
    public val maximumCoordinate: Int,
) : IncomingServerGameMessage

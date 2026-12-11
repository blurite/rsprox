package net.rsprox.protocol.rs3.game.outgoing.model.selection

import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage

public data class SetLocOpOverride(
    public val paramId: Int,
    public val opIndex: Int,
    public val op: String,
    public val cursor: Int,
    public val paramValue: Int,
) : IncomingServerGameMessage

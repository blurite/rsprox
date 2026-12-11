package net.rsprox.protocol.rs3.game.incoming.model.events

import net.rsprot.protocol.ClientProtCategory
import net.rsprot.protocol.message.IncomingGameMessage
import net.rsprox.protocol.game.incoming.model.GameClientProtCategory

/** A plugin event report. Some field meanings are still unverified. */
public data class PluginEvent(
    public val field0: Int,
    public val field1: Int,
    public val field2: Int,
    public val field3: Int,
    public val field4: Int,
) : IncomingGameMessage {
    override val category: ClientProtCategory
        get() = GameClientProtCategory.CLIENT_EVENT
}

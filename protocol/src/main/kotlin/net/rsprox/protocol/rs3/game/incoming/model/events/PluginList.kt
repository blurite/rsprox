package net.rsprox.protocol.rs3.game.incoming.model.events

import net.rsprot.protocol.ClientProtCategory
import net.rsprot.protocol.message.IncomingGameMessage
import net.rsprox.protocol.game.incoming.model.GameClientProtCategory

/** One chunk of the plugin list sent at login. */
public data class PluginList(
    public val done: Boolean,
    public val entries: List<Entry>,
) : IncomingGameMessage {
    override val category: ClientProtCategory
        get() = GameClientProtCategory.CLIENT_EVENT

    public data class Entry(
        public val pluginId: Int,
        public val version: Int,
        public val sourceHash: Int,
        public val enabled: Int,
    )
}

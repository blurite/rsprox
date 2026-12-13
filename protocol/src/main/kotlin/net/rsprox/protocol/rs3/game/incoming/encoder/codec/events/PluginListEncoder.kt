package net.rsprox.protocol.rs3.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.PluginList
import net.rsprox.protocol.toInt

public class PluginListEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, PluginList> {
    override fun encode(
        buffer: JagByteBuf,
        message: PluginList,
    ) {
        require(message.entries.size in 1..38) { "Invalid plugin batch size" }
        buffer.p1(message.done.toInt())
        buffer.p2(message.entries.size)
        for (entry in message.entries) {
            buffer.p4(entry.pluginId)
            buffer.p4(entry.version)
            buffer.p4(entry.sourceHash)
            buffer.p1(entry.enabled)
        }
    }
}

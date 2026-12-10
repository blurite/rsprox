package net.rsprox.protocol.rs3v950beta.game.incoming.decoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.events.PluginList
import net.rsprox.protocol.session.Session

internal class PluginListDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<PluginList> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): PluginList {
        val done = buffer.g1()
        val count = buffer.g2()
        require(done in 0..1 && count in 1..38 && buffer.readableBytes() == count * 13) {
            "Invalid plugin batch framing"
        }
        val entries =
            List(count) {
                val pluginId = buffer.g4()
                val version = buffer.g4()
                val sourceHash = buffer.g4()
                val enabled = buffer.g1()
                PluginList.Entry(pluginId, version, sourceHash, enabled)
            }
        return PluginList(done == 1, entries)
    }
}

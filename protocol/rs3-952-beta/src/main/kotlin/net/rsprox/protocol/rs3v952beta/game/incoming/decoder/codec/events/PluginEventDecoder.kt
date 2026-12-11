package net.rsprox.protocol.rs3v952beta.game.incoming.decoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.events.PluginEvent
import net.rsprox.protocol.session.Session

internal class PluginEventDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<PluginEvent> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): PluginEvent {
        require(buffer.readableBytes() == 14) { "Invalid plugin event length" }
        val field3 = buffer.g4Alt3()
        val field4 = buffer.g1Alt1()
        val field0 = buffer.g1()
        val field2 = buffer.g4()
        val field1 = buffer.g4Alt2()
        return PluginEvent(field0, field1, field2, field3, field4)
    }
}

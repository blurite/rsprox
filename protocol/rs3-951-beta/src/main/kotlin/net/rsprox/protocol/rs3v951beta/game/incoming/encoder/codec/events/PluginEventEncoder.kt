package net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.PluginEvent
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt

internal class PluginEventEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, PluginEvent> {
    override fun encode(
        buffer: JagByteBuf,
        message: PluginEvent,
    ) {
        buffer.p1Alt1(message.field0)
        buffer.p4Alt3(message.field1)
        buffer.p4Alt2(message.field2)
        buffer.p1Alt1(message.field4)
        buffer.p4(message.field3)
    }
}

package net.rsprox.protocol.rs3.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.EventKeyboard

@Consistent
public class EventKeyboardEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, EventKeyboard> {
    override fun encode(
        buffer: JagByteBuf,
        message: EventKeyboard,
    ) {
        require(message.events.isNotEmpty()) { "Keyboard payload has no records" }
        for (event in message.events) {
            buffer.p1(event.key)
            buffer.p3(event.delta)
        }
    }
}

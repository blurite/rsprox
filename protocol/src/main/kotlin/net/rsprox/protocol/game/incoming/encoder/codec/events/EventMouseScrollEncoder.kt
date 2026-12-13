package net.rsprox.protocol.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.events.EventMouseScroll

@Consistent
public class EventMouseScrollEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, EventMouseScroll> {
    override fun encode(
        buffer: JagByteBuf,
        message: EventMouseScroll,
    ) {
        buffer.p2(message.mouseWheelRotation)
    }
}

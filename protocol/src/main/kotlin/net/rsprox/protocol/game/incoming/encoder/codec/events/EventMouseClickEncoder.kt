package net.rsprox.protocol.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.events.EventMouseClick
import net.rsprox.protocol.toInt

@Consistent
public class EventMouseClickEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, EventMouseClick> {
    override fun encode(
        buffer: JagByteBuf,
        message: EventMouseClick,
    ) {
        buffer.p2((message.lastTransmittedMouseClick shl 1) or message.rightClick.toInt())
        buffer.p2(message.x)
        buffer.p2(message.y)
    }
}

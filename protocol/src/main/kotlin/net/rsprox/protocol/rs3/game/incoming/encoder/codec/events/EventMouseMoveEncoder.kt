package net.rsprox.protocol.rs3.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.EventMouseMove

@Consistent
public class EventMouseMoveEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, EventMouseMove> {
    override fun encode(
        buffer: JagByteBuf,
        message: EventMouseMove,
    ) {
        buffer.p1(message.meanRemainder)
        buffer.p1(message.remainder)
        buffer.writeMouseMovements(message.movements, nativeMouse = false)
    }
}

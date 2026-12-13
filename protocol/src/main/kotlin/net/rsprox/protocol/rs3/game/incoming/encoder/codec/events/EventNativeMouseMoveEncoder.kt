package net.rsprox.protocol.rs3.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.EventNativeMouseMove

@Consistent
public class EventNativeMouseMoveEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, EventNativeMouseMove> {
    override fun encode(
        buffer: JagByteBuf,
        message: EventNativeMouseMove,
    ) {
        buffer.p1(message.meanRemainder)
        buffer.p1(message.remainder)
        buffer.writeMouseMovements(message.movements, nativeMouse = true)
    }
}

package net.rsprox.protocol.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.events.EventMouseMove

@Consistent
public class EventMouseMoveEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, EventMouseMove> {
    override fun encode(
        buffer: JagByteBuf,
        message: EventMouseMove,
    ) {
        buffer.p1(message.stepExcess)
        buffer.p1(message.endExcess)
        for (index in 0..<message.movements.length) {
            buffer.writeMouseMovement(message.movements.getMousePosChange(index))
        }
    }
}

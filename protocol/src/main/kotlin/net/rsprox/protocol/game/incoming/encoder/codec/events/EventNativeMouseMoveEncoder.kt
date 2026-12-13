package net.rsprox.protocol.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.events.EventNativeMouseMove

@Consistent
public class EventNativeMouseMoveEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, EventNativeMouseMove> {
    override fun encode(
        buffer: JagByteBuf,
        message: EventNativeMouseMove,
    ) {
        buffer.p1(message.stepExcess)
        buffer.p1(message.endExcess)
        for (index in 0..<message.movements.length) {
            val movement = message.movements.getMousePosChange(index)
            buffer.writeMouseMovement(movement)
            require(
                movement.lastMouseButton <= UByte.MAX_VALUE.toInt(),
            ) { "Native mouse movement requires a button byte" }
            buffer.p1(movement.lastMouseButton)
        }
    }
}

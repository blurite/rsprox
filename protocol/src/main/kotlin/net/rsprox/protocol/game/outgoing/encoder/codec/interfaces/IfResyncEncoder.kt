package net.rsprox.protocol.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfResync

@Consistent
public class IfResyncEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, IfResync> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfResync,
    ) {
        require(message.subInterfaces.size <= UShort.MAX_VALUE.toInt())
        buffer.p2(message.topLevelInterface)
        buffer.p2(message.subInterfaces.size)
        for (sub in message.subInterfaces) {
            buffer.p4(sub.destinationCombinedId.combinedId)
            buffer.p2(sub.interfaceId)
            buffer.p1(sub.type)
        }
        for (event in message.events) {
            buffer.p4(event.combinedId.combinedId)
            buffer.p2(event.start)
            buffer.p2(event.end)
            buffer.p4(event.events)
        }
    }
}

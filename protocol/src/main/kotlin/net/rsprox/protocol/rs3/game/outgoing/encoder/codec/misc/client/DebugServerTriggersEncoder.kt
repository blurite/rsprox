package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.DebugServerTriggers

@Consistent
public class DebugServerTriggersEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, DebugServerTriggers> {
    override fun encode(
        buffer: JagByteBuf,
        message: DebugServerTriggers,
    ) {
        require(message.records.size == (message.endExclusive - message.start).coerceAtLeast(0)) {
            "Incorrect debug trigger count"
        }
        buffer.p2(message.interfaceId)
        buffer.p2(message.start)
        buffer.p2(message.endExclusive)
        for ((first, second, third) in message.records) {
            buffer.p1(first)
            buffer.p1(second)
            buffer.p1(third)
        }
    }
}

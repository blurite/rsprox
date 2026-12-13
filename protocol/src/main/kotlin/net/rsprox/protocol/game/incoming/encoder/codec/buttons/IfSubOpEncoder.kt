package net.rsprox.protocol.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.buttons.IfSubOp

@Consistent
public class IfSubOpEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, IfSubOp> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSubOp,
    ) {
        buffer.p4(message.combinedId)
        buffer.p2(message.sub)
        buffer.p2(message.obj)
        buffer.p1(message.op)
        buffer.p1(message.subop)
    }
}

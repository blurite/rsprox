package net.rsprox.protocol.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfCloseSub

@Consistent
public class IfCloseSubEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, IfCloseSub> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfCloseSub,
    ) {
        buffer.p4(message.combinedId.combinedId)
    }
}

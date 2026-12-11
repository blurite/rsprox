package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.account

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.account.CreateCheckEmailReply

@Consistent
public class CreateCheckEmailReplyEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, CreateCheckEmailReply> {
    override fun encode(
        buffer: JagByteBuf,
        message: CreateCheckEmailReply,
    ) {
        buffer.p1(message.response)
    }
}

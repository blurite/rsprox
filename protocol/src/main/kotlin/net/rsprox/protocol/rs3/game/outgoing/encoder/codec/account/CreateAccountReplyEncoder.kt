package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.account

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.account.CreateAccountReply

@Consistent
public class CreateAccountReplyEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, CreateAccountReply> {
    override fun encode(
        buffer: JagByteBuf,
        message: CreateAccountReply,
    ) {
        buffer.p1(message.response)
    }
}

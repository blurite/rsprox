package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.account

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.account.CreateAccountReply
import net.rsprox.protocol.session.Session

@Consistent
public class CreateAccountReplyDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<CreateAccountReply> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): CreateAccountReply {
        val response = buffer.g1()
        return CreateAccountReply(
            response,
        )
    }
}

package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.account

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.account.CreateCheckEmailReply
import net.rsprox.protocol.session.Session

@Consistent
public class CreateCheckEmailReplyDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<CreateCheckEmailReply> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): CreateCheckEmailReply {
        val response = buffer.g1()
        return CreateCheckEmailReply(
            response,
        )
    }
}

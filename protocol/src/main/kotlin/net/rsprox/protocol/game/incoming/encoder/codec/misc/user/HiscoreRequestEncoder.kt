package net.rsprox.protocol.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.user.HiscoreRequest

@Consistent
public class HiscoreRequestEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, HiscoreRequest> {
    override fun encode(
        buffer: JagByteBuf,
        message: HiscoreRequest,
    ) {
        buffer.p1(message.requestId)
        buffer.p1(message.type)
        buffer.pjstr(message.name)
    }
}

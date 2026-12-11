package net.rsprox.protocol.game.incoming.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.misc.client.Idle
import net.rsprox.protocol.session.Session

@Consistent
public class IdleDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<Idle> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): Idle {
        return Idle
    }
}

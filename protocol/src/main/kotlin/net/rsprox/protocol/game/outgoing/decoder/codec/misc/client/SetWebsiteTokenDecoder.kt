package net.rsprox.protocol.game.outgoing.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.misc.client.SetWebsiteToken
import net.rsprox.protocol.session.Session

@Consistent
public class SetWebsiteTokenDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<SetWebsiteToken> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): SetWebsiteToken {
        val token = buffer.gjstr()
        return SetWebsiteToken(
            token,
        )
    }
}

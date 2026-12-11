package net.rsprox.protocol.game.outgoing.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.misc.client.ZBuf
import net.rsprox.protocol.session.Session

@Consistent
public class ZBufDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<ZBuf> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ZBuf {
        val enabled = buffer.gboolean()
        return ZBuf(enabled)
    }
}

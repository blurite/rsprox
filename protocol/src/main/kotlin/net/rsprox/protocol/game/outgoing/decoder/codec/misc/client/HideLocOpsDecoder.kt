package net.rsprox.protocol.game.outgoing.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.misc.client.HideLocOps
import net.rsprox.protocol.session.Session

@Consistent
public class HideLocOpsDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<HideLocOps> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): HideLocOps {
        val hidden = buffer.gboolean()
        return HideLocOps(hidden)
    }
}

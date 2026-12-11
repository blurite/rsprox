package net.rsprox.protocol.game.outgoing.decoder.codec.varp

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.varp.VarpSync
import net.rsprox.protocol.session.Session

@Consistent
public class VarpSyncDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<VarpSync> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): VarpSync {
        return VarpSync
    }
}

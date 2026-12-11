package net.rsprox.protocol.game.outgoing.decoder.codec.varp

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.varp.VarpReset
import net.rsprox.protocol.session.Session

@Consistent
public class VarpResetDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<VarpReset> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): VarpReset {
        return VarpReset
    }
}

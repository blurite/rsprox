package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.camera.CamReset
import net.rsprox.protocol.session.Session

@Consistent
public class CamResetDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<CamReset> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): CamReset {
        return CamReset
    }
}

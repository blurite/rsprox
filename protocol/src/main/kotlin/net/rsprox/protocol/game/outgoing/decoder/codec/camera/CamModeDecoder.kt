package net.rsprox.protocol.game.outgoing.decoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.camera.CamMode
import net.rsprox.protocol.session.Session

@Consistent
public class CamModeDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<CamMode> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): CamMode {
        val mode = buffer.g1()
        return CamMode(
            mode,
        )
    }
}

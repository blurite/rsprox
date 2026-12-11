package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.camera.Cam2Enable
import net.rsprox.protocol.session.Session

@Consistent
public class Cam2EnableDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<Cam2Enable> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): Cam2Enable {
        val enabled = buffer.g1() == 1
        return Cam2Enable(
            enabled,
        )
    }
}

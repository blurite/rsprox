package net.rsprox.protocol.game.outgoing.decoder.codec.camera

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.camera.OculusSync
import net.rsprox.protocol.session.Session

@Consistent
public class OculusSyncDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<OculusSync> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): OculusSync {
        val value = buffer.g4()
        return OculusSync(value)
    }
}

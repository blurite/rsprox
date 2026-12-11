package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.VorbisSoundGroupStop
import net.rsprox.protocol.session.Session

@Consistent
public class VorbisSoundGroupStopDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<VorbisSoundGroupStop> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): VorbisSoundGroupStop {
        val group = buffer.g2()
        return VorbisSoundGroupStop(
            group = group,
        )
    }
}

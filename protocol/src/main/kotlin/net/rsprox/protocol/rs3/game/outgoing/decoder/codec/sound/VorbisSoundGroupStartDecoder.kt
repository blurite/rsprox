package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.VorbisSoundGroupStart
import net.rsprox.protocol.session.Session

@Consistent
public class VorbisSoundGroupStartDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<VorbisSoundGroupStart> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): VorbisSoundGroupStart {
        val group = buffer.g2()
        return VorbisSoundGroupStart(
            group = group,
        )
    }
}

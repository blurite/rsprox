package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.SoundAreaV1
import net.rsprox.protocol.session.Session

@Consistent
public class SoundAreaV1Decoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<SoundAreaV1> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): SoundAreaV1 {
        val coordinate = buffer.g1()
        val id = buffer.g4()
        val loopsAndRange = buffer.g1()
        val delay = buffer.g1()
        val volume = buffer.g1()
        val rate = buffer.g2()
        return SoundAreaV1(
            coordinate = coordinate,
            id = id,
            loopsAndRange = loopsAndRange,
            delay = delay,
            volume = volume,
            rate = rate,
        )
    }
}

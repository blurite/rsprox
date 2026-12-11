package net.rsprox.protocol.game.incoming.decoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.misc.client.SoundJingleEnd
import net.rsprox.protocol.session.Session

@Consistent
public class SoundJingleEndDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<SoundJingleEnd> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): SoundJingleEnd {
        val jingle = buffer.g4()
        return SoundJingleEnd(jingle)
    }
}

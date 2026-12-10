package net.rsprox.protocol.rs3v950beta.game.incoming.decoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.events.SoundSongEnd
import net.rsprox.protocol.session.Session

@Consistent
internal class SoundSongEndDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<SoundSongEnd> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): SoundSongEnd {
        val song = buffer.g4()
        return SoundSongEnd(
            song,
        )
    }
}

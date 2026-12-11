package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.VorbisPreloadSounds
import net.rsprox.protocol.session.Session

@Consistent
public class VorbisPreloadSoundsDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<VorbisPreloadSounds> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): VorbisPreloadSounds {
        val id = buffer.g4()
        return VorbisPreloadSounds(
            id = id,
        )
    }
}

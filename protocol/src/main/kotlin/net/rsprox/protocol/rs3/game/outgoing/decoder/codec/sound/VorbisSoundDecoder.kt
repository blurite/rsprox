package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.VorbisSound
import net.rsprox.protocol.session.Session

@Consistent
public class VorbisSoundDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<VorbisSound> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): VorbisSound {
        val soundId = buffer.g4()
        val loops = buffer.g1()
        val delay = buffer.g2()
        val volume = buffer.g1()
        val pitch = buffer.g2()
        return VorbisSound(
            soundId,
            loops,
            delay,
            volume,
            pitch,
        )
    }
}

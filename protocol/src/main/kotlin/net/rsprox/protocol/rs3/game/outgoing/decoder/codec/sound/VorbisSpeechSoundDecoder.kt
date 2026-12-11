package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.VorbisSpeechSound
import net.rsprox.protocol.session.Session

@Consistent
public class VorbisSpeechSoundDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<VorbisSpeechSound> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): VorbisSpeechSound {
        val id = buffer.g4()
        val loops = buffer.g1()
        val delay = buffer.g2()
        val volume = buffer.g1()
        return VorbisSpeechSound(
            id = id,
            loops = loops,
            delay = delay,
            volume = volume,
        )
    }
}

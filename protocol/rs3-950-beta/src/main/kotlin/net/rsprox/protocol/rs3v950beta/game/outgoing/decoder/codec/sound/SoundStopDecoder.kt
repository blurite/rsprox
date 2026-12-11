package net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.SoundStop
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class SoundStopDecoder : ProxyMessageDecoder<SoundStop> {
    override val prot: ClientProt = GameServerProt.SOUND_STOP

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): SoundStop {
        val id = buffer.g4()
        val group = buffer.g2()
        return SoundStop(
            id = id,
            group = group,
        )
    }
}

package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.VorbisSpeechStop
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class VorbisSpeechStopDecoder : ProxyMessageDecoder<VorbisSpeechStop> {
    override val prot: ClientProt = GameServerProt.VORBIS_SPEECH_STOP

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): VorbisSpeechStop {
        return VorbisSpeechStop
    }
}

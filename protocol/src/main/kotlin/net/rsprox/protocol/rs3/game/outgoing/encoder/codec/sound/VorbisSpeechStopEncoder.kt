package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.VorbisSpeechStop

@Consistent
public class VorbisSpeechStopEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, VorbisSpeechStop> {
    override fun encode(
        buffer: JagByteBuf,
        message: VorbisSpeechStop,
    ) {
        // This packet has no payload.
    }
}

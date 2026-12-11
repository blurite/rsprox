package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.VorbisSpeechSound

@Consistent
public class VorbisSpeechSoundEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, VorbisSpeechSound> {
    override fun encode(
        buffer: JagByteBuf,
        message: VorbisSpeechSound,
    ) {
        buffer.p4(message.id)
        buffer.p1(message.loops)
        buffer.p2(message.delay)
        buffer.p1(message.volume)
    }
}

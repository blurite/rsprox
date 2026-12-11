package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.SoundStop

@Consistent
public class SoundStopEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, SoundStop> {
    override fun encode(
        buffer: JagByteBuf,
        message: SoundStop,
    ) {
        buffer.p4(message.id)
        buffer.p2(message.group)
    }
}

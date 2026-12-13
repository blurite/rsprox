package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.SoundMixbussSetLevel

@Consistent
public class SoundMixbussSetLevelEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, SoundMixbussSetLevel> {
    override fun encode(
        buffer: JagByteBuf,
        message: SoundMixbussSetLevel,
    ) {
        buffer.p2(message.bus)
        buffer.p2(message.level)
    }
}

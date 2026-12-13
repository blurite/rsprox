package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.SoundMixbussAdd

@Consistent
public class SoundMixbussAddEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, SoundMixbussAdd> {
    override fun encode(
        buffer: JagByteBuf,
        message: SoundMixbussAdd,
    ) {
        buffer.p2(message.bus)
        buffer.p2(message.parent)
        buffer.p2(message.level)
    }
}

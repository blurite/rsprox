package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.VorbisPreloadSounds

@Consistent
public class VorbisPreloadSoundsEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, VorbisPreloadSounds> {
    override fun encode(
        buffer: JagByteBuf,
        message: VorbisPreloadSounds,
    ) {
        buffer.p4(message.id)
    }
}

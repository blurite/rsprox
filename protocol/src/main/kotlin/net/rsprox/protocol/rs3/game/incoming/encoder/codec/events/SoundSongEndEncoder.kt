package net.rsprox.protocol.rs3.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.SoundSongEnd

@Consistent
public class SoundSongEndEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, SoundSongEnd> {
    override fun encode(
        buffer: JagByteBuf,
        message: SoundSongEnd,
    ) {
        buffer.p4(message.song)
    }
}

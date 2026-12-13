package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.sound

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.sound.MidiSongStop

@Consistent
public class MidiSongStopEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, MidiSongStop> {
    override fun encode(
        buffer: JagByteBuf,
        message: MidiSongStop,
    ) {
        // This packet has no payload.
    }
}

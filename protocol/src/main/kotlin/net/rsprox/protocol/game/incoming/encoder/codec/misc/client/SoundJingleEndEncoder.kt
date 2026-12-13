package net.rsprox.protocol.game.incoming.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.client.SoundJingleEnd

@Consistent
public class SoundJingleEndEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, SoundJingleEnd> {
    override fun encode(
        buffer: JagByteBuf,
        message: SoundJingleEnd,
    ) {
        buffer.p4(message.jingleId)
    }
}

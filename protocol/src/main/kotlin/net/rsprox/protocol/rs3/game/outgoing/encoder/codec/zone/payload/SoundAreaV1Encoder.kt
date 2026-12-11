package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.SoundAreaV1

@Consistent
public class SoundAreaV1Encoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, SoundAreaV1> {
    override fun encode(
        buffer: JagByteBuf,
        message: SoundAreaV1,
    ) {
        buffer.p1(message.coordinate)
        buffer.p4(message.id)
        buffer.p1(message.loopsAndRange)
        buffer.p1(message.delay)
        buffer.p1(message.volume)
        buffer.p2(message.rate)
    }
}

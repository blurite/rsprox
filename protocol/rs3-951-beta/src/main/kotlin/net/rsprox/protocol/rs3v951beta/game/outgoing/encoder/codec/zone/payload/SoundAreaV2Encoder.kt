package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.SoundAreaV2
import net.rsprox.protocol.toInt

internal class SoundAreaV2Encoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, SoundAreaV2> {
    override fun encode(
        buffer: JagByteBuf,
        message: SoundAreaV2,
    ) {
        buffer.p1(message.coordinate)
        buffer.p4(message.id)
        buffer.p1(message.loopsAndRange)
        buffer.p1(message.delay)
        buffer.p1(message.volume)
        buffer.p2(message.rate)
        buffer.p1(message.speech.toInt())
    }
}

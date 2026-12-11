package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.TextCoord

@Consistent
public class TextCoordEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, TextCoord> {
    override fun encode(
        buffer: JagByteBuf,
        message: TextCoord,
    ) {
        buffer.p1(message.ignored ?: 0)
        buffer.p1((message.xInZone shl 4) or message.zInZone)
        buffer.p2(message.duration)
        buffer.p1(message.height)
        buffer.p3(message.rgb)
        buffer.pjstr(message.text)
    }
}

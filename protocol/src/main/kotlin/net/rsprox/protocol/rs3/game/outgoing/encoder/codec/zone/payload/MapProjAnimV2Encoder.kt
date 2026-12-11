package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.MapProjAnimV2

@Consistent
public class MapProjAnimV2Encoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, MapProjAnimV2> {
    override fun encode(
        buffer: JagByteBuf,
        message: MapProjAnimV2,
    ) {
        buffer.p1(message.coordinate)
        buffer.p1(message.deltaX)
        buffer.p1(message.deltaZ)
        buffer.p3(message.target)
        buffer.p2(message.id)
        buffer.p2(message.startHeight)
        buffer.p2(message.endHeight)
        buffer.p2(message.startTime)
        buffer.p2(message.endTime)
        buffer.p1(message.angle)
        buffer.p2(message.progress)
        buffer.p1(message.unused0)
        buffer.p1(message.unused1)
        buffer.p1(message.unused2)
        buffer.p3(message.startOffset.packed)
        buffer.p3(message.endOffset.packed)
    }
}

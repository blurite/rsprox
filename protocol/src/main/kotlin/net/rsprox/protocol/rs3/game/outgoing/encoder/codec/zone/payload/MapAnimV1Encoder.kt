package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.MapAnimV1

@Consistent
public class MapAnimV1Encoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, MapAnimV1> {
    override fun encode(
        buffer: JagByteBuf,
        message: MapAnimV1,
    ) {
        buffer.p1((message.xInZone shl 4) or message.zInZone)
        buffer.p2(message.id)
        buffer.p2(message.height)
        buffer.p2(message.packedDelay)
        buffer.p1(message.rotation)
        buffer.p1(message.unused0)
        buffer.p1(message.unused1)
        buffer.p1(message.unused2)
    }
}

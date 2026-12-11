package net.rsprox.protocol.game.outgoing.encoder.codec.map

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.map.RebuildWorldEntityV2

@Consistent
public class RebuildWorldEntityV2Encoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, RebuildWorldEntityV2> {
    override fun encode(
        buffer: JagByteBuf,
        message: RebuildWorldEntityV2,
    ) {
        buffer.p2(message.baseX)
        buffer.p2(message.baseZ)
        buffer.writeBuildArea(message.buildArea)
    }
}

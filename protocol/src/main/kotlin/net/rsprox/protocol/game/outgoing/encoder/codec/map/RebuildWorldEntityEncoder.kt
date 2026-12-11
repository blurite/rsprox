package net.rsprox.protocol.game.outgoing.encoder.codec.map

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.map.RebuildWorldEntity

@Consistent
public class RebuildWorldEntityEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, RebuildWorldEntity> {
    override fun encode(
        buffer: JagByteBuf,
        message: RebuildWorldEntity,
    ) {
        require(message.index == null && message.playerInfoInitBlock == null) { "This revision uses the active world" }
        buffer.p2(message.baseX)
        buffer.p2(message.baseZ)
        buffer.writeLegacyBuildArea(message.buildArea, message.keys)
    }
}

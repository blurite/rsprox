package net.rsprox.protocol.game.outgoing.encoder.codec.map

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.map.RebuildWorldEntity

@Consistent
public class RebuildWorldEntityWithPlayerInfoEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, RebuildWorldEntity> {
    override fun encode(
        buffer: JagByteBuf,
        message: RebuildWorldEntity,
    ) {
        buffer.p2(requireNotNull(message.index))
        buffer.p2(message.baseX)
        buffer.p2(message.baseZ)
        buffer.writePlayerInfoInit(requireNotNull(message.playerInfoInitBlock))
        buffer.writeLegacyBuildArea(message.buildArea, message.keys)
    }
}

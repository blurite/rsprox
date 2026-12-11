package net.rsprox.protocol.v225.game.outgoing.encoder.codec.map

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.map.writeLegacyBuildArea
import net.rsprox.protocol.game.outgoing.model.map.RebuildRegion
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v225.game.outgoing.decoder.prot.GameServerProt

internal class RebuildRegionEncoder : MessageEncoder<GameServerProt, RebuildRegion> {
    override val prot: GameServerProt = GameServerProt.REBUILD_REGION

    override fun encode(
        buffer: JagByteBuf,
        message: RebuildRegion,
    ) {
        buffer.p2(message.zoneZ)
        buffer.p2(message.zoneX)
        buffer.p1Alt2(message.reload.toInt())
        buffer.writeLegacyBuildArea(message.buildArea, message.keys)
    }
}

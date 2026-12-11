package net.rsprox.protocol.v242.game.outgoing.encoder.codec.map

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.encoder.codec.map.writeBuildArea
import net.rsprox.protocol.game.outgoing.model.map.RebuildRegionV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v242.game.outgoing.decoder.prot.GameServerProt

internal class RebuildRegionV2Encoder : MessageEncoder<GameServerProt, RebuildRegionV2> {
    override val prot: GameServerProt = GameServerProt.REBUILD_REGION_V2

    override fun encode(
        buffer: JagByteBuf,
        message: RebuildRegionV2,
    ) {
        buffer.p2Alt1(message.zoneZ)
        buffer.p2Alt2(message.zoneX)
        buffer.p1Alt2(message.reload.toInt())
        buffer.writeBuildArea(message.buildArea)
    }
}

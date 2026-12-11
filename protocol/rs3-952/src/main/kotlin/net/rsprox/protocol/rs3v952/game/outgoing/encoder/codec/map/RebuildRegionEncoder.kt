package net.rsprox.protocol.rs3v952.game.outgoing.encoder.codec.map

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.map.writeInitialPlayerPositions
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.map.writeRegionTemplates
import net.rsprox.protocol.rs3.game.outgoing.model.map.RebuildRegion
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt

internal class RebuildRegionEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, RebuildRegion> {
    override fun encode(
        buffer: JagByteBuf,
        message: RebuildRegion,
    ) {
        message.playerInfoInit?.let { buffer.writeInitialPlayerPositions(it) }
        buffer.p1Alt1(message.npcCoordinateBits)
        buffer.p1Alt2(message.format)
        buffer.p1Alt3(message.mode)
        buffer.p1(message.reserved)
        buffer.p2Alt2(message.centerZoneZ)
        buffer.p2Alt1(message.centerZoneX)
        buffer.p2(message.regionOriginX)
        buffer.p2(message.regionOriginZ)
        buffer.p1(message.rows)
        buffer.p1(message.columns)
        buffer.writeRegionTemplates(message)
    }
}

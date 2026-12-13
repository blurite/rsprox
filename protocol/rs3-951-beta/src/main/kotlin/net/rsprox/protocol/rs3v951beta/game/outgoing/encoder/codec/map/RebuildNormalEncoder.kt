package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.map

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.map.writeInitialPlayerPositions
import net.rsprox.protocol.rs3.game.outgoing.model.map.RebuildNormal
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class RebuildNormalEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, RebuildNormal> {
    override fun encode(
        buffer: JagByteBuf,
        message: RebuildNormal,
    ) {
        message.playerInfoInit?.let { buffer.writeInitialPlayerPositions(it) }
        buffer.p1(message.reserved ushr Byte.SIZE_BITS)
        buffer.p1(message.reserved)
        buffer.p1Alt3(message.format)
        buffer.p2(message.centerZoneZ)
        buffer.p1Alt3(message.npcCoordinateBits)
        buffer.p2Alt2(message.centerZoneX)
        buffer.p2(message.worldAreaId)
        buffer.p4(message.minimumCoordinate)
        buffer.p4(message.maximumCoordinate)
    }
}

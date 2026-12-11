package net.rsprox.protocol.v230.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocMerge
import net.rsprox.protocol.v230.game.outgoing.decoder.prot.GameServerProt

internal class LocMergeEncoder : MessageEncoder<GameServerProt, LocMerge> {
    override val prot: GameServerProt = GameServerProt.LOC_MERGE

    override fun encode(
        buffer: JagByteBuf,
        message: LocMerge,
    ) {
        buffer.p1Alt1(message.maxX)
        buffer.p1Alt1(message.locPropertiesPacked)
        buffer.p2Alt3(message.id)
        buffer.p2Alt3(message.start)
        buffer.p1Alt1(message.maxZ)
        buffer.p1(message.minX)
        buffer.p2Alt3(message.index)
        buffer.p1(message.coordInZonePacked)
        buffer.p1Alt2(message.minZ)
        buffer.p2(message.end)
    }
}

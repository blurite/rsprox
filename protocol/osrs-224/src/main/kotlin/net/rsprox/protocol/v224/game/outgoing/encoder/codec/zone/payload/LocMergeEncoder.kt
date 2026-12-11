package net.rsprox.protocol.v224.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocMerge
import net.rsprox.protocol.v224.game.outgoing.decoder.prot.GameServerProt

internal class LocMergeEncoder : MessageEncoder<GameServerProt, LocMerge> {
    override val prot: GameServerProt = GameServerProt.LOC_MERGE

    override fun encode(
        buffer: JagByteBuf,
        message: LocMerge,
    ) {
        buffer.p1Alt1(message.maxZ)
        buffer.p1Alt3(message.coordInZonePacked)
        buffer.p2Alt1(message.id)
        buffer.p1Alt3(message.locPropertiesPacked)
        buffer.p2(message.end)
        buffer.p1(message.minZ)
        buffer.p1Alt2(message.minX)
        buffer.p1(message.maxX)
        buffer.p2(message.index)
        buffer.p2Alt2(message.start)
    }
}

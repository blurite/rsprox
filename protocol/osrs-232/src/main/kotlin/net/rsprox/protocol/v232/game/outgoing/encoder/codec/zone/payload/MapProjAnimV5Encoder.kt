package net.rsprox.protocol.v232.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.MapProjAnimV5
import net.rsprox.protocol.v232.game.outgoing.decoder.prot.GameServerProt

internal class MapProjAnimV5Encoder : MessageEncoder<GameServerProt, MapProjAnimV5> {
    override val prot: GameServerProt = GameServerProt.MAP_PROJANIM_V5

    override fun encode(
        buffer: JagByteBuf,
        message: MapProjAnimV5,
    ) {
        buffer.p2(message.startHeight)
        buffer.p2Alt3(message.progress)
        buffer.p2(message.id)
        buffer.p2Alt1(message.endTime)
        buffer.p2Alt3(message.endHeight)
        buffer.p1Alt2(message.angle)
        buffer.p4Alt1(message.end.packed)
        buffer.p3Alt2(message.sourceIndex)
        buffer.p2Alt3(message.startTime)
        buffer.p1(message.coordInZonePacked)
        buffer.p3Alt2(message.targetIndex)
    }
}

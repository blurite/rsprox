package net.rsprox.protocol.v231.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.MapProjAnimV5
import net.rsprox.protocol.v231.game.outgoing.decoder.prot.GameServerProt

internal class MapProjAnimV5Encoder : MessageEncoder<GameServerProt, MapProjAnimV5> {
    override val prot: GameServerProt = GameServerProt.MAP_PROJANIM_V5

    override fun encode(
        buffer: JagByteBuf,
        message: MapProjAnimV5,
    ) {
        buffer.p2Alt2(message.endHeight)
        buffer.p4(message.end.packed)
        buffer.p2Alt1(message.startHeight)
        buffer.p2(message.id)
        buffer.p1Alt3(message.coordInZonePacked)
        buffer.p2Alt2(message.startTime)
        buffer.p3Alt2(message.targetIndex)
        buffer.p2Alt2(message.endTime)
        buffer.p1(message.angle)
        buffer.p2Alt3(message.progress)
        buffer.p3Alt1(message.sourceIndex)
    }
}

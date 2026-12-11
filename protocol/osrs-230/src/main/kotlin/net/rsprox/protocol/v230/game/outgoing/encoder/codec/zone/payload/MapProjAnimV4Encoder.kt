package net.rsprox.protocol.v230.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.MapProjAnimV4
import net.rsprox.protocol.v230.game.outgoing.decoder.prot.GameServerProt

internal class MapProjAnimV4Encoder : MessageEncoder<GameServerProt, MapProjAnimV4> {
    override val prot: GameServerProt = GameServerProt.MAP_PROJANIM_V4

    override fun encode(
        buffer: JagByteBuf,
        message: MapProjAnimV4,
    ) {
        buffer.p3Alt2(message.targetIndex)
        buffer.p2(message.endTime)
        buffer.p3Alt1(message.sourceIndex)
        buffer.p1Alt2(message.startHeight)
        buffer.p2Alt1(message.progress)
        buffer.p2Alt3(message.id)
        buffer.p1Alt3(message.deltaX)
        buffer.p1Alt2(message.deltaZ)
        buffer.p1Alt1(message.angle)
        buffer.p1Alt2(message.endHeight)
        buffer.p1(message.coordInZonePacked)
        buffer.p2Alt1(message.startTime)
    }
}

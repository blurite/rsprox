package net.rsprox.protocol.v229.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.MapProjAnimV4
import net.rsprox.protocol.v229.game.outgoing.decoder.prot.GameServerProt

internal class MapProjAnimV4Encoder : MessageEncoder<GameServerProt, MapProjAnimV4> {
    override val prot: GameServerProt = GameServerProt.MAP_PROJANIM_V4

    override fun encode(
        buffer: JagByteBuf,
        message: MapProjAnimV4,
    ) {
        buffer.p3Alt3(message.targetIndex)
        buffer.p2(message.endTime)
        buffer.p1Alt1(message.deltaX)
        buffer.p1Alt3(message.endHeight)
        buffer.p1(message.angle)
        buffer.p2Alt1(message.startTime)
        buffer.p3Alt2(message.sourceIndex)
        buffer.p2Alt1(message.progress)
        buffer.p1Alt1(message.deltaZ)
        buffer.p2(message.id)
        buffer.p1Alt3(message.startHeight)
        buffer.p1Alt1(message.coordInZonePacked)
    }
}

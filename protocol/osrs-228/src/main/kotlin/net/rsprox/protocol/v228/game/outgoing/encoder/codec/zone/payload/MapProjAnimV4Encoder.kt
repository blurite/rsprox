package net.rsprox.protocol.v228.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.MapProjAnimV4
import net.rsprox.protocol.v228.game.outgoing.decoder.prot.GameServerProt

internal class MapProjAnimV4Encoder : MessageEncoder<GameServerProt, MapProjAnimV4> {
    override val prot: GameServerProt = GameServerProt.MAP_PROJANIM_V4

    override fun encode(
        buffer: JagByteBuf,
        message: MapProjAnimV4,
    ) {
        buffer.p1Alt2(message.endHeight)
        buffer.p1(message.angle)
        buffer.p2(message.progress)
        buffer.p3Alt2(message.targetIndex)
        buffer.p1(message.startHeight)
        buffer.p1(message.coordInZonePacked)
        buffer.p1Alt2(message.deltaX)
        buffer.p2Alt2(message.id)
        buffer.p2Alt1(message.endTime)
        buffer.p2Alt1(message.startTime)
        buffer.p1(message.deltaZ)
        buffer.p3Alt2(message.sourceIndex)
    }
}

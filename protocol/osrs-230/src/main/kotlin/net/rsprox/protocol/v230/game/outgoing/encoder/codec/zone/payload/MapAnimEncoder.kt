package net.rsprox.protocol.v230.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.MapAnim
import net.rsprox.protocol.v230.game.outgoing.decoder.prot.GameServerProt

internal class MapAnimEncoder : MessageEncoder<GameServerProt, MapAnim> {
    override val prot: GameServerProt = GameServerProt.MAP_ANIM

    override fun encode(
        buffer: JagByteBuf,
        message: MapAnim,
    ) {
        buffer.p1(message.coordInZonePacked)
        buffer.p1Alt3(message.height)
        buffer.p2(message.delay)
        buffer.p2(message.id)
    }
}

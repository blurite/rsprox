package net.rsprox.protocol.v223.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.MapAnim
import net.rsprox.protocol.v223.game.outgoing.decoder.prot.GameServerProt

internal class MapAnimEncoder : MessageEncoder<GameServerProt, MapAnim> {
    override val prot: GameServerProt = GameServerProt.MAP_ANIM

    override fun encode(
        buffer: JagByteBuf,
        message: MapAnim,
    ) {
        buffer.p1Alt1(message.coordInZonePacked)
        buffer.p1Alt2(message.height)
        buffer.p2Alt2(message.delay)
        buffer.p2Alt1(message.id)
    }
}

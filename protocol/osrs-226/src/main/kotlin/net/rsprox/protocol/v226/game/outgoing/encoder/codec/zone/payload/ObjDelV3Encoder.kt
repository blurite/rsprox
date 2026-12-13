package net.rsprox.protocol.v226.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjDelV3
import net.rsprox.protocol.v226.game.outgoing.decoder.prot.GameServerProt

internal class ObjDelV3Encoder : MessageEncoder<GameServerProt, ObjDelV3> {
    override val prot: GameServerProt = GameServerProt.OBJ_DEL_V3

    override fun encode(
        buffer: JagByteBuf,
        message: ObjDelV3,
    ) {
        buffer.p1Alt3(message.coordInZonePacked)
        buffer.p2Alt2(message.id)
        buffer.p4Alt1(message.quantity)
    }
}

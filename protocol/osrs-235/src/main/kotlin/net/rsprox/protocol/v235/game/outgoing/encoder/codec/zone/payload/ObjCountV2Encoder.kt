package net.rsprox.protocol.v235.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjCountV2
import net.rsprox.protocol.v235.game.outgoing.decoder.prot.GameServerProt

internal class ObjCountV2Encoder : MessageEncoder<GameServerProt, ObjCountV2> {
    override val prot: GameServerProt = GameServerProt.OBJ_COUNT_V2

    override fun encode(
        buffer: JagByteBuf,
        message: ObjCountV2,
    ) {
        buffer.p2Alt3(message.id)
        buffer.p4Alt3(message.oldQuantity)
        buffer.p4Alt1(message.newQuantity)
        buffer.p1Alt2(message.coordInZonePacked)
    }
}

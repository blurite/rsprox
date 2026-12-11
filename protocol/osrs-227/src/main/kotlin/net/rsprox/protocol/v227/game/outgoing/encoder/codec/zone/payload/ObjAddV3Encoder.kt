package net.rsprox.protocol.v227.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjAddV3
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v227.game.outgoing.decoder.prot.GameServerProt

internal class ObjAddV3Encoder : MessageEncoder<GameServerProt, ObjAddV3> {
    override val prot: GameServerProt = GameServerProt.OBJ_ADD_V3

    override fun encode(
        buffer: JagByteBuf,
        message: ObjAddV3,
    ) {
        buffer.p1Alt1(message.ownershipType)
        buffer.p1(message.opFlags.value)
        buffer.p2(message.timeUntilPublic)
        buffer.p2Alt2(message.timeUntilDespawn)
        buffer.p2Alt1(message.id)
        buffer.p4Alt3(message.quantity)
        buffer.p1Alt3(message.coordInZonePacked)
        buffer.p1Alt3(message.neverBecomesPublic.toInt())
    }
}

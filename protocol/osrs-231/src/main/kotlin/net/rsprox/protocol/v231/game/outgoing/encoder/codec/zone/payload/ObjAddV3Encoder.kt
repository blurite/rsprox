package net.rsprox.protocol.v231.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjAddV3
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v231.game.outgoing.decoder.prot.GameServerProt

internal class ObjAddV3Encoder : MessageEncoder<GameServerProt, ObjAddV3> {
    override val prot: GameServerProt = GameServerProt.OBJ_ADD_V3

    override fun encode(
        buffer: JagByteBuf,
        message: ObjAddV3,
    ) {
        buffer.p2Alt2(message.id)
        buffer.p1Alt2(message.coordInZonePacked)
        buffer.p1Alt2(message.ownershipType)
        buffer.p4Alt1(message.quantity)
        buffer.p2Alt2(message.timeUntilDespawn)
        buffer.p2(message.timeUntilPublic)
        buffer.p1Alt3(message.neverBecomesPublic.toInt())
        buffer.p1(message.opFlags.value)
    }
}

package net.rsprox.protocol.v232.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ObjAddSpecific
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v232.game.outgoing.decoder.prot.GameServerProt

internal class ObjAddSpecificEncoder : MessageEncoder<GameServerProt, ObjAddSpecific> {
    override val prot: GameServerProt = GameServerProt.OBJ_ADD_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: ObjAddSpecific,
    ) {
        buffer.p1Alt3(message.ownershipType)
        buffer.p1Alt3(message.opFlags.value)
        buffer.p4Alt1(message.quantity)
        buffer.p1(message.neverBecomesPublic.toInt())
        buffer.p2Alt3(message.timeUntilPublic)
        buffer.p2(message.id)
        buffer.p2(message.timeUntilDespawn)
        buffer.p4Alt3(message.coordGrid.packed)
    }
}

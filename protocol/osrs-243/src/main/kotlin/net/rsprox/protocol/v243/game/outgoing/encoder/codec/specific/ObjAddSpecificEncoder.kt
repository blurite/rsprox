package net.rsprox.protocol.v243.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ObjAddSpecific
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt

internal class ObjAddSpecificEncoder : MessageEncoder<GameServerProt, ObjAddSpecific> {
    override val prot: GameServerProt = GameServerProt.OBJ_ADD_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: ObjAddSpecific,
    ) {
        buffer.p2Alt3(message.timeUntilPublic)
        buffer.p2(message.timeUntilDespawn)
        buffer.p1Alt2(message.ownershipType)
        buffer.p1Alt2(message.opFlags.value)
        buffer.p4(message.quantity)
        buffer.p4(message.coordGrid.packed)
        buffer.p1Alt1(message.neverBecomesPublic.toInt())
        buffer.p2(message.id)
    }
}

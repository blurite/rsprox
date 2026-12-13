package net.rsprox.protocol.v238.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ObjAddSpecific
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v238.game.outgoing.decoder.prot.GameServerProt

internal class ObjAddSpecificEncoder : MessageEncoder<GameServerProt, ObjAddSpecific> {
    override val prot: GameServerProt = GameServerProt.OBJ_ADD_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: ObjAddSpecific,
    ) {
        buffer.p2(message.timeUntilDespawn)
        buffer.p4Alt1(message.quantity)
        buffer.p4Alt2(message.coordGrid.packed)
        buffer.p1Alt2(message.opFlags.value)
        buffer.p1(message.ownershipType)
        buffer.p2(message.id)
        buffer.p1(message.neverBecomesPublic.toInt())
        buffer.p2Alt2(message.timeUntilPublic)
    }
}

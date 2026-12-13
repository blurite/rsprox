package net.rsprox.protocol.v236.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ObjAddSpecific
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v236.game.outgoing.decoder.prot.GameServerProt

internal class ObjAddSpecificEncoder : MessageEncoder<GameServerProt, ObjAddSpecific> {
    override val prot: GameServerProt = GameServerProt.OBJ_ADD_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: ObjAddSpecific,
    ) {
        buffer.p4Alt1(message.coordGrid.packed)
        buffer.p2Alt3(message.timeUntilPublic)
        buffer.p2Alt2(message.timeUntilDespawn)
        buffer.p4Alt3(message.quantity)
        buffer.p2Alt1(message.id)
        buffer.p1Alt3(message.neverBecomesPublic.toInt())
        buffer.p1Alt3(message.ownershipType)
        buffer.p1Alt1(message.opFlags.value)
    }
}

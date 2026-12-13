package net.rsprox.protocol.v239.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ObjAddSpecific
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v239.game.outgoing.decoder.prot.GameServerProt

internal class ObjAddSpecificEncoder : MessageEncoder<GameServerProt, ObjAddSpecific> {
    override val prot: GameServerProt = GameServerProt.OBJ_ADD_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: ObjAddSpecific,
    ) {
        buffer.p2(message.timeUntilPublic)
        buffer.p2Alt1(message.id)
        buffer.p2Alt1(message.timeUntilDespawn)
        buffer.p1Alt3(message.neverBecomesPublic.toInt())
        buffer.p1(message.ownershipType)
        buffer.p1Alt2(message.opFlags.value)
        buffer.p4Alt2(message.coordGrid.packed)
        buffer.p4Alt3(message.quantity)
    }
}

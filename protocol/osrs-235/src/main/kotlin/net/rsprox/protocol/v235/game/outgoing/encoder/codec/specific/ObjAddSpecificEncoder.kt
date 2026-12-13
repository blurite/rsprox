package net.rsprox.protocol.v235.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ObjAddSpecific
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v235.game.outgoing.decoder.prot.GameServerProt

internal class ObjAddSpecificEncoder : MessageEncoder<GameServerProt, ObjAddSpecific> {
    override val prot: GameServerProt = GameServerProt.OBJ_ADD_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: ObjAddSpecific,
    ) {
        buffer.p2Alt3(message.timeUntilDespawn)
        buffer.p1(message.neverBecomesPublic.toInt())
        buffer.p4Alt3(message.coordGrid.packed)
        buffer.p2(message.id)
        buffer.p2Alt2(message.timeUntilPublic)
        buffer.p1Alt2(message.opFlags.value)
        buffer.p1Alt2(message.ownershipType)
        buffer.p4(message.quantity)
    }
}

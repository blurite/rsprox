package net.rsprox.protocol.v240.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ObjCountSpecific
import net.rsprox.protocol.v240.game.outgoing.decoder.prot.GameServerProt

internal class ObjCountSpecificEncoder : MessageEncoder<GameServerProt, ObjCountSpecific> {
    override val prot: GameServerProt = GameServerProt.OBJ_COUNT_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: ObjCountSpecific,
    ) {
        buffer.p2Alt1(message.id)
        buffer.p4Alt2(message.coordGrid.packed)
        buffer.p4Alt1(message.oldQuantity)
        buffer.p4Alt2(message.newQuantity)
    }
}

package net.rsprox.protocol.v232.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ObjDelSpecific
import net.rsprox.protocol.v232.game.outgoing.decoder.prot.GameServerProt

internal class ObjDelSpecificEncoder : MessageEncoder<GameServerProt, ObjDelSpecific> {
    override val prot: GameServerProt = GameServerProt.OBJ_DEL_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: ObjDelSpecific,
    ) {
        buffer.p2Alt3(message.id)
        buffer.p4Alt1(message.coordGrid.packed)
        buffer.p4Alt2(message.quantity)
    }
}

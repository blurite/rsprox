package net.rsprox.protocol.v238.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ObjDelSpecific
import net.rsprox.protocol.v238.game.outgoing.decoder.prot.GameServerProt

internal class ObjDelSpecificEncoder : MessageEncoder<GameServerProt, ObjDelSpecific> {
    override val prot: GameServerProt = GameServerProt.OBJ_DEL_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: ObjDelSpecific,
    ) {
        buffer.p4(message.quantity)
        buffer.p2(message.id)
        buffer.p4Alt3(message.coordGrid.packed)
    }
}

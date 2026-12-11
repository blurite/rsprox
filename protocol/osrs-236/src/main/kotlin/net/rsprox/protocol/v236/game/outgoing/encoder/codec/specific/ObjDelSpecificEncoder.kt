package net.rsprox.protocol.v236.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ObjDelSpecific
import net.rsprox.protocol.v236.game.outgoing.decoder.prot.GameServerProt

internal class ObjDelSpecificEncoder : MessageEncoder<GameServerProt, ObjDelSpecific> {
    override val prot: GameServerProt = GameServerProt.OBJ_DEL_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: ObjDelSpecific,
    ) {
        buffer.p4Alt2(message.quantity)
        buffer.p4Alt3(message.coordGrid.packed)
        buffer.p2Alt1(message.id)
    }
}

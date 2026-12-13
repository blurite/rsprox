package net.rsprox.protocol.v241.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ObjUncustomiseSpecific
import net.rsprox.protocol.v241.game.outgoing.decoder.prot.GameServerProt

internal class ObjUncustomiseSpecificEncoder : MessageEncoder<GameServerProt, ObjUncustomiseSpecific> {
    override val prot: GameServerProt = GameServerProt.OBJ_UNCUSTOMISE_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: ObjUncustomiseSpecific,
    ) {
        buffer.p2Alt2(message.id)
        buffer.p4(message.coordGrid.packed)
        buffer.p4Alt1(message.quantity)
    }
}

package net.rsprox.protocol.v233.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ObjCustomiseSpecific
import net.rsprox.protocol.v233.game.outgoing.decoder.prot.GameServerProt

internal class ObjCustomiseSpecificEncoder : MessageEncoder<GameServerProt, ObjCustomiseSpecific> {
    override val prot: GameServerProt = GameServerProt.OBJ_CUSTOMISE_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: ObjCustomiseSpecific,
    ) {
        buffer.p2(message.recolIndex)
        buffer.p2Alt2(message.retexIndex)
        buffer.p2Alt3(message.model)
        buffer.p4Alt3(message.quantity)
        buffer.p4Alt1(message.coordGrid.packed)
        buffer.p2Alt1(message.id)
        buffer.p2Alt1(message.recol)
        buffer.p2Alt3(message.retex)
    }
}

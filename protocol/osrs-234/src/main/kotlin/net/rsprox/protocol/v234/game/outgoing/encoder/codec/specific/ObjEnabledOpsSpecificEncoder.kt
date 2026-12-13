package net.rsprox.protocol.v234.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.ObjEnabledOpsSpecific
import net.rsprox.protocol.v234.game.outgoing.decoder.prot.GameServerProt

internal class ObjEnabledOpsSpecificEncoder : MessageEncoder<GameServerProt, ObjEnabledOpsSpecific> {
    override val prot: GameServerProt = GameServerProt.OBJ_ENABLED_OPS_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: ObjEnabledOpsSpecific,
    ) {
        buffer.p1(message.opFlags.value)
        buffer.p4Alt3(message.coordGrid.packed)
        buffer.p2Alt3(message.id)
    }
}

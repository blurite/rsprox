package net.rsprox.protocol.v232.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjEnabledOps
import net.rsprox.protocol.v232.game.outgoing.decoder.prot.GameServerProt

internal class ObjEnabledOpsEncoder : MessageEncoder<GameServerProt, ObjEnabledOps> {
    override val prot: GameServerProt = GameServerProt.OBJ_ENABLED_OPS

    override fun encode(
        buffer: JagByteBuf,
        message: ObjEnabledOps,
    ) {
        buffer.p1Alt3(message.opFlags.value)
        buffer.p2Alt2(message.id)
        buffer.p1Alt1(message.coordInZonePacked)
    }
}

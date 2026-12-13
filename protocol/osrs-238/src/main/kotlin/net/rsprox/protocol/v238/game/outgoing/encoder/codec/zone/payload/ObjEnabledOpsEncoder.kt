package net.rsprox.protocol.v238.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjEnabledOps
import net.rsprox.protocol.v238.game.outgoing.decoder.prot.GameServerProt

internal class ObjEnabledOpsEncoder : MessageEncoder<GameServerProt, ObjEnabledOps> {
    override val prot: GameServerProt = GameServerProt.OBJ_ENABLED_OPS

    override fun encode(
        buffer: JagByteBuf,
        message: ObjEnabledOps,
    ) {
        buffer.p2Alt1(message.id)
        buffer.p1Alt2(message.opFlags.value)
        buffer.p1Alt2(message.coordInZonePacked)
    }
}

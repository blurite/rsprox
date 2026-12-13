package net.rsprox.protocol.v243.game.incoming.encoder.codec.objs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.objs.OpObjV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v243.game.incoming.decoder.prot.GameClientProt

internal class OpObj4V2Encoder : MessageEncoder<GameClientProt, OpObjV2> {
    override val prot: GameClientProt = GameClientProt.OPOBJ4_V2

    override fun encode(
        buffer: JagByteBuf,
        message: OpObjV2,
    ) {
        require(message.op == 4) { "OPOBJ4_V2 requires op 4" }
        buffer.p1Alt1(message.controlKey.toInt())
        buffer.p2Alt3(message.x)
        buffer.p1Alt1(message.subop)
        buffer.p2Alt1(message.id)
        buffer.p2Alt2(message.z)
    }
}

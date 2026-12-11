package net.rsprox.protocol.v238.game.incoming.encoder.codec.objs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.objs.OpObjV2
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v238.game.incoming.decoder.prot.GameClientProt

internal class OpObj3V2Encoder : MessageEncoder<GameClientProt, OpObjV2> {
    override val prot: GameClientProt = GameClientProt.OPOBJ3_V2

    override fun encode(
        buffer: JagByteBuf,
        message: OpObjV2,
    ) {
        require(message.op == 3) { "OPOBJ3_V2 requires op 3" }
        buffer.p2Alt2(message.x)
        buffer.p2Alt3(message.z)
        buffer.p1Alt2(message.controlKey.toInt())
        buffer.p1Alt3(message.subop)
        buffer.p2(message.id)
    }
}

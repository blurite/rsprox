package net.rsprox.protocol.v237.game.incoming.encoder.codec.objs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.objs.OpObj
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v237.game.incoming.decoder.prot.GameClientProt

internal class OpObj1Encoder : MessageEncoder<GameClientProt, OpObj> {
    override val prot: GameClientProt = GameClientProt.OPOBJ1

    override fun encode(
        buffer: JagByteBuf,
        message: OpObj,
    ) {
        require(message.op == 1) { "OPOBJ1 requires op 1" }
        buffer.p2Alt3(message.x)
        buffer.p2Alt2(message.z)
        buffer.p2Alt2(message.id)
        buffer.p1Alt2(message.controlKey.toInt())
    }
}

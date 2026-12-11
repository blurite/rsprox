package net.rsprox.protocol.v235.game.incoming.encoder.codec.objs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.objs.OpObj
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v235.game.incoming.decoder.prot.GameClientProt

internal class OpObj5Encoder : MessageEncoder<GameClientProt, OpObj> {
    override val prot: GameClientProt = GameClientProt.OPOBJ5

    override fun encode(
        buffer: JagByteBuf,
        message: OpObj,
    ) {
        require(message.op == 5) { "OPOBJ5 requires op 5" }
        buffer.p2Alt1(message.id)
        buffer.p2Alt3(message.x)
        buffer.p2Alt2(message.z)
        buffer.p1Alt3(message.controlKey.toInt())
    }
}

package net.rsprox.protocol.v236.game.incoming.encoder.codec.objs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.objs.OpObj
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v236.game.incoming.decoder.prot.GameClientProt

internal class OpObj2Encoder : MessageEncoder<GameClientProt, OpObj> {
    override val prot: GameClientProt = GameClientProt.OPOBJ2

    override fun encode(
        buffer: JagByteBuf,
        message: OpObj,
    ) {
        require(message.op == 2) { "OPOBJ2 requires op 2" }
        buffer.p2Alt2(message.x)
        buffer.p1Alt1(message.controlKey.toInt())
        buffer.p2Alt1(message.z)
        buffer.p2Alt1(message.id)
    }
}

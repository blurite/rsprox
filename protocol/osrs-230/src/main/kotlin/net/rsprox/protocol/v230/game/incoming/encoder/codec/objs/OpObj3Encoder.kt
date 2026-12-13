package net.rsprox.protocol.v230.game.incoming.encoder.codec.objs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.objs.OpObj
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v230.game.incoming.decoder.prot.GameClientProt

internal class OpObj3Encoder : MessageEncoder<GameClientProt, OpObj> {
    override val prot: GameClientProt = GameClientProt.OPOBJ3

    override fun encode(
        buffer: JagByteBuf,
        message: OpObj,
    ) {
        require(message.op == 3) { "OPOBJ3 requires op 3" }
        buffer.p1Alt2(message.controlKey.toInt())
        buffer.p2Alt2(message.id)
        buffer.p2Alt2(message.x)
        buffer.p2Alt1(message.z)
    }
}

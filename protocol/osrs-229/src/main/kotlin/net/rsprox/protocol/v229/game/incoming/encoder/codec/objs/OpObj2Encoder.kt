package net.rsprox.protocol.v229.game.incoming.encoder.codec.objs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.objs.OpObj
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v229.game.incoming.decoder.prot.GameClientProt

internal class OpObj2Encoder : MessageEncoder<GameClientProt, OpObj> {
    override val prot: GameClientProt = GameClientProt.OPOBJ2

    override fun encode(
        buffer: JagByteBuf,
        message: OpObj,
    ) {
        require(message.op == 2) { "OPOBJ2 requires op 2" }
        buffer.p2Alt3(message.x)
        buffer.p2Alt3(message.id)
        buffer.p1Alt2(message.controlKey.toInt())
        buffer.p2Alt3(message.z)
    }
}

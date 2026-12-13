package net.rsprox.protocol.v228.game.incoming.encoder.codec.objs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.objs.OpObj
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v228.game.incoming.decoder.prot.GameClientProt

internal class OpObj4Encoder : MessageEncoder<GameClientProt, OpObj> {
    override val prot: GameClientProt = GameClientProt.OPOBJ4

    override fun encode(
        buffer: JagByteBuf,
        message: OpObj,
    ) {
        require(message.op == 4) { "OPOBJ4 requires op 4" }
        buffer.p2Alt3(message.z)
        buffer.p2Alt3(message.id)
        buffer.p2Alt2(message.x)
        buffer.p1Alt2(message.controlKey.toInt())
    }
}

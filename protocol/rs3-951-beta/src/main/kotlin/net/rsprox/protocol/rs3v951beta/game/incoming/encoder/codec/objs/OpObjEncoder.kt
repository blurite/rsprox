package net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.objs

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.objs.OpObj
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt
import net.rsprox.protocol.toInt

internal class OpObjEncoder(
    override val prot: GameClientProt,
    private val op: Int,
) : MessageEncoder<GameClientProt, OpObj> {
    override fun encode(
        buffer: JagByteBuf,
        message: OpObj,
    ) {
        val flags = message.flags ?: message.controlKey.toInt()
        require(flags in 0..UByte.MAX_VALUE.toInt() && (flags and 1 != 0) == message.controlKey) {
            "Object operation flags disagree with the control key"
        }
        require(message.op == op) { "Unexpected operation for $prot" }
        buffer.p2Alt3(message.z)
        buffer.p2Alt3(message.x)
        buffer.p1Alt2(flags)
        buffer.p3Alt3(message.id)
    }
}

package net.rsprox.protocol.rs3v952beta.game.incoming.decoder.codec.objs

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.objs.OpObj
import net.rsprox.protocol.session.Session

internal class OpObjDecoder(
    override val prot: ClientProt,
    private val op: Int,
) : ProxyMessageDecoder<OpObj> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): OpObj {
        val z = buffer.g2()
        val x = buffer.g2Alt1()
        val id = buffer.g3Alt3()
        val flags = buffer.g1Alt1()
        val controlKey = flags and 1 != 0
        return OpObj(id, x, z, op, controlKey, flags)
    }
}

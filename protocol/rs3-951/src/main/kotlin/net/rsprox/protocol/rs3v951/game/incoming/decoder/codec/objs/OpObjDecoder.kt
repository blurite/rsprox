package net.rsprox.protocol.rs3v951.game.incoming.decoder.codec.objs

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
        val x = buffer.g2Alt1()
        val z = buffer.g2Alt3()
        val flags = buffer.g1()
        val id = buffer.g3()
        val controlKey = flags and 1 != 0
        return OpObj(id, x, z, op, controlKey, flags)
    }
}

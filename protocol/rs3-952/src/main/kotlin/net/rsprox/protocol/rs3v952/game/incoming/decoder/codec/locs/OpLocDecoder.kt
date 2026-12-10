package net.rsprox.protocol.rs3v952.game.incoming.decoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.locs.OpLoc
import net.rsprox.protocol.session.Session

internal class OpLocDecoder(
    override val prot: ClientProt,
    private val op: Int,
) : ProxyMessageDecoder<OpLoc> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): OpLoc {
        val x = buffer.g2()
        val controlKey = buffer.g1Alt1() and 1 != 0
        val z = buffer.g2Alt1()
        val id = buffer.g4Alt2()
        return OpLoc(id, x, z, op, controlKey)
    }
}

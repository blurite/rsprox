package net.rsprox.protocol.rs3v950beta.game.incoming.decoder.codec.locs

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
        val controlKey = buffer.g1Alt3() and 1 != 0
        val id = buffer.g4Alt2()
        val z = buffer.g2Alt3()
        val x = buffer.g2Alt2()
        return OpLoc(id, x, z, op, controlKey)
    }
}

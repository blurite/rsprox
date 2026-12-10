package net.rsprox.protocol.rs3v950beta.game.incoming.decoder.codec.npcs

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.npcs.OpNpc
import net.rsprox.protocol.session.Session

internal class OpNpcDecoder(
    override val prot: ClientProt,
    private val op: Int,
) : ProxyMessageDecoder<OpNpc> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): OpNpc {
        val controlKey = buffer.g1() and 1 != 0
        val index = buffer.g2Alt2()
        return OpNpc(
            index,
            op,
            controlKey,
        )
    }
}

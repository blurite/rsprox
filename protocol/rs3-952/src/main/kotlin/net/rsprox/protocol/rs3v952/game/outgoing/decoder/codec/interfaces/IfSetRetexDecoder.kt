package net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt2
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetRetex
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfSetRetexDecoder : ProxyMessageDecoder<IfSetRetex> {
    override val prot: ClientProt = GameServerProt.IF_SETRETEX

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfSetRetex {
        val source = buffer.g2Alt3()
        val destination = buffer.g2Alt3()
        val index = buffer.g1Alt1()
        val combinedId = buffer.gCombinedIdAlt2()
        return IfSetRetex(destination, index, source, combinedId)
    }
}

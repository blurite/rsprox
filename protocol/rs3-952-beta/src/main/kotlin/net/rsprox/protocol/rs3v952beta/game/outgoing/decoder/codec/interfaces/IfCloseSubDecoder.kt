package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt1
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfCloseSub
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfCloseSubDecoder : ProxyMessageDecoder<IfCloseSub> {
    override val prot: ClientProt = GameServerProt.IF_CLOSESUB

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfCloseSub {
        val combinedId = buffer.gCombinedIdAlt1()
        return IfCloseSub(combinedId)
    }
}

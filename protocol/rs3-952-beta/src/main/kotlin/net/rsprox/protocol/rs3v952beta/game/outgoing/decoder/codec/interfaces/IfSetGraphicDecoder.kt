package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt1
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetGraphic
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfSetGraphicDecoder : ProxyMessageDecoder<IfSetGraphic> {
    override val prot: ClientProt = GameServerProt.IF_SETGRAPHIC

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfSetGraphic {
        val graphicId = buffer.g4Alt2()
        val combinedId = buffer.gCombinedIdAlt1()
        return IfSetGraphic(
            combinedId,
            graphicId,
        )
    }
}

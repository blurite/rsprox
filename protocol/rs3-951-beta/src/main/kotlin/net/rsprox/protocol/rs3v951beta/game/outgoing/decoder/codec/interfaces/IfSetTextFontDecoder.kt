package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt3
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetTextFont
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfSetTextFontDecoder : ProxyMessageDecoder<IfSetTextFont> {
    override val prot: ClientProt = GameServerProt.IF_SETTEXTFONT

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfSetTextFont {
        val fontId = buffer.g4Alt3()
        val combinedId = buffer.gCombinedIdAlt3()
        return IfSetTextFont(
            combinedId,
            fontId,
        )
    }
}

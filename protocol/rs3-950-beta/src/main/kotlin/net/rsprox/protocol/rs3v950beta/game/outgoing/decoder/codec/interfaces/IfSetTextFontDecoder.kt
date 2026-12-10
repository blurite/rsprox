package net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedId
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetTextFont
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfSetTextFontDecoder : ProxyMessageDecoder<IfSetTextFont> {
    override val prot: ClientProt = GameServerProt.IF_SETTEXTFONT

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfSetTextFont {
        val combinedId = buffer.gCombinedId()
        val fontId = buffer.g4Alt2()
        return IfSetTextFont(
            combinedId,
            fontId,
        )
    }
}

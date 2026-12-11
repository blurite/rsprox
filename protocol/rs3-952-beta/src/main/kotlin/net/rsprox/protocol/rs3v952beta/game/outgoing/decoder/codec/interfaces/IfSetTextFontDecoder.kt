package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedId
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetTextFont
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfSetTextFontDecoder : ProxyMessageDecoder<IfSetTextFont> {
    override val prot: ClientProt = GameServerProt.IF_SETTEXTFONT

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfSetTextFont {
        val fontId = buffer.g4Alt2()
        val combinedId = buffer.gCombinedId()
        return IfSetTextFont(
            combinedId,
            fontId,
        )
    }
}

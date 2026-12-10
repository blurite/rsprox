package net.rsprox.protocol.rs3v952beta.game.incoming.decoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.buffer.gStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfTextChange
import net.rsprox.protocol.session.Session

internal class IfTextChangeDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<IfTextChange> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfTextChange {
        val sub = buffer.g2Alt3()
        val combinedId = buffer.g4Alt3()
        val text = buffer.gStringCp1252()
        return IfTextChange(
            combinedId,
            sub,
            text,
        )
    }
}

package net.rsprox.protocol.rs3v950beta.game.incoming.decoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt2
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfPlayer
import net.rsprox.protocol.rs3v950beta.buffer.readNativeString
import net.rsprox.protocol.session.Session

internal class IfPlayerDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<IfPlayer> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfPlayer {
        val playerName = buffer.readNativeString()
        val linkType = buffer.g1Alt2()
        val op = buffer.g1Alt2()
        val combinedId = buffer.gCombinedIdAlt2()
        val sub = buffer.g2Alt1()
        return IfPlayer(
            playerName = playerName,
            combinedId = combinedId,
            op = op,
            sub = sub,
            linkType = linkType,
        )
    }
}

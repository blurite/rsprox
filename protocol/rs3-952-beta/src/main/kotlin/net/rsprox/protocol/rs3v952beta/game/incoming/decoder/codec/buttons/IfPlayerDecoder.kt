package net.rsprox.protocol.rs3v952beta.game.incoming.decoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedId
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfPlayer
import net.rsprox.protocol.rs3v952beta.buffer.readNativeString
import net.rsprox.protocol.session.Session

internal class IfPlayerDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<IfPlayer> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfPlayer {
        val playerName = buffer.readNativeString()
        val op = buffer.g1Alt2()
        val sub = buffer.g2()
        val combinedId = buffer.gCombinedId()
        val linkType = buffer.g1Alt2()
        return IfPlayer(
            playerName = playerName,
            combinedId = combinedId,
            op = op,
            sub = sub,
            linkType = linkType,
        )
    }
}

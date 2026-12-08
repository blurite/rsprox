package net.rsprox.protocol.rs3v952beta.game.incoming.decoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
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
        val crmName = buffer.readNativeString()
        val operation = buffer.g1Alt1()
        val combinedId = buffer.g4()
        val sub = buffer.g2Alt2()
        val crmType = buffer.g1Alt2()
        return IfPlayer(
            crmName,
            combinedId,
            operation,
            sub,
            crmType,
        )
    }
}

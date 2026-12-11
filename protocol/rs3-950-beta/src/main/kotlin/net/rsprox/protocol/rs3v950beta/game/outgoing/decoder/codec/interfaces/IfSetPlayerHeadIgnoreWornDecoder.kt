package net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt1
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerHeadIgnoreWorn
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfSetPlayerHeadIgnoreWornDecoder : ProxyMessageDecoder<IfSetPlayerHeadIgnoreWorn> {
    override val prot: ClientProt = GameServerProt.IF_SETPLAYERHEAD_IGNOREWORN

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfSetPlayerHeadIgnoreWorn {
        val playerIndex = buffer.g2Alt2()
        val appearanceIdHigh = buffer.g2Alt1()
        val appearanceIdLow = buffer.g2Alt2()
        val combinedId = buffer.gCombinedIdAlt1()
        return IfSetPlayerHeadIgnoreWorn(
            appearanceId = (appearanceIdHigh shl 16) or appearanceIdLow,
            playerIndex = playerIndex,
            combinedId = combinedId,
        )
    }
}

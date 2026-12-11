package net.rsprox.protocol.rs3v951.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt2
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPlayerHeadIgnoreWorn
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfSetPlayerHeadIgnoreWornDecoder : ProxyMessageDecoder<IfSetPlayerHeadIgnoreWorn> {
    override val prot: ClientProt = GameServerProt.IF_SETPLAYERHEAD_IGNOREWORN

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfSetPlayerHeadIgnoreWorn {
        val combinedId = buffer.gCombinedIdAlt2()
        val appearanceIdLow = buffer.g2()
        val playerIndex = buffer.g2Alt3()
        val appearanceIdHigh = buffer.g2Alt3()
        return IfSetPlayerHeadIgnoreWorn(
            appearanceId = (appearanceIdHigh shl 16) or appearanceIdLow,
            playerIndex = playerIndex,
            combinedId = combinedId,
        )
    }
}

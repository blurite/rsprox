package net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt3
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActivePlayer
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfOpenSubActivePlayerDecoder : ProxyMessageDecoder<IfOpenSubActivePlayer> {
    override val prot: ClientProt = GameServerProt.IF_OPENSUB_ACTIVE_PLAYER

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfOpenSubActivePlayer {
        val xtea0 = buffer.g4Alt2()
        val xtea1 = buffer.g4Alt1()
        val playerIndex = buffer.g2()
        val destinationCombinedId = buffer.gCombinedIdAlt3()
        val xtea2 = buffer.g4Alt3()
        val xtea3 = buffer.g4Alt2()
        val interfaceId = buffer.g2Alt1()
        val layer = buffer.g1Alt3()
        return IfOpenSubActivePlayer(
            xtea0 = xtea0,
            xtea1 = xtea1,
            playerIndex = playerIndex,
            destinationCombinedId = destinationCombinedId,
            xtea2 = xtea2,
            xtea3 = xtea3,
            interfaceId = interfaceId,
            layer = layer,
        )
    }
}

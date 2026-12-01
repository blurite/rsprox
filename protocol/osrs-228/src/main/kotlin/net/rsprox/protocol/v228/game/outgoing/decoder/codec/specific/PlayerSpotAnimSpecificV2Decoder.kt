package net.rsprox.protocol.v228.game.outgoing.decoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.specific.PlayerSpotAnimSpecificV2
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v228.game.outgoing.decoder.prot.GameServerProt

internal class PlayerSpotAnimSpecificV2Decoder : ProxyMessageDecoder<PlayerSpotAnimSpecificV2> {
    override val prot: ClientProt = GameServerProt.PLAYER_SPOTANIM_SPECIFIC_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): PlayerSpotAnimSpecificV2 {
        val packed = buffer.g4Alt3()
        val index = buffer.g2Alt1()
        val id = buffer.g2Alt2()
        val slot = buffer.g1Alt3()
        val height = packed ushr 16
        val delay = packed and 0xFFFF
        return PlayerSpotAnimSpecificV2(
            index,
            id,
            slot,
            height,
            delay,
        )
    }
}

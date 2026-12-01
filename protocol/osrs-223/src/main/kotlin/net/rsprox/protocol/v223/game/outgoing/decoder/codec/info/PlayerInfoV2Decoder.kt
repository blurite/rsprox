package net.rsprox.protocol.v223.game.outgoing.decoder.codec.info

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoV2
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.session.getActiveWorld
import net.rsprox.protocol.session.getWorld
import net.rsprox.protocol.v223.game.outgoing.decoder.prot.GameServerProt

internal class PlayerInfoV2Decoder : ProxyMessageDecoder<PlayerInfoV2> {
    override val prot: ClientProt = GameServerProt.PLAYER_INFO_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): PlayerInfoV2 {
        val activeWorld = session.getActiveWorld()
        val world = session.getWorld(activeWorld)
        return world.playerInfoV2.decode(buffer.buffer)
    }
}

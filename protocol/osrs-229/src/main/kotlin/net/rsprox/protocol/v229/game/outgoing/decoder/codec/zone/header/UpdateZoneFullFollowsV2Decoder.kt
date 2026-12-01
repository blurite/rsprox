package net.rsprox.protocol.v229.game.outgoing.decoder.codec.zone.header

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.zone.header.UpdateZoneFullFollowsV2
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v229.game.outgoing.decoder.prot.GameServerProt

internal class UpdateZoneFullFollowsV2Decoder : ProxyMessageDecoder<UpdateZoneFullFollowsV2> {
    override val prot: ClientProt = GameServerProt.UPDATE_ZONE_FULL_FOLLOWS_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UpdateZoneFullFollowsV2 {
        val level = buffer.g1Alt1()
        val zoneZ = buffer.g1Alt3()
        val zoneX = buffer.g1Alt1()
        return UpdateZoneFullFollowsV2(
            zoneX,
            zoneZ,
            level,
        )
    }
}

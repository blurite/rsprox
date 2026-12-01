package net.rsprox.protocol.v236.game.outgoing.decoder.codec.zone.header

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.zone.header.UpdateZonePartialFollowsV2
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v236.game.outgoing.decoder.prot.GameServerProt

internal class UpdateZonePartialFollowsV2Decoder : ProxyMessageDecoder<UpdateZonePartialFollowsV2> {
    override val prot: ClientProt = GameServerProt.UPDATE_ZONE_PARTIAL_FOLLOWS_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UpdateZonePartialFollowsV2 {
        val level = buffer.g1Alt2()
        val zoneX = buffer.g1Alt1()
        val zoneZ = buffer.g1Alt1()
        return UpdateZonePartialFollowsV2(
            zoneX,
            zoneZ,
            level,
        )
    }
}

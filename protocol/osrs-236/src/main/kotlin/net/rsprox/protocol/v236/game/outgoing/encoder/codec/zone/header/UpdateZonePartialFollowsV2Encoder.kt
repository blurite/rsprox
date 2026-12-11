package net.rsprox.protocol.v236.game.outgoing.encoder.codec.zone.header

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.header.UpdateZonePartialFollowsV2
import net.rsprox.protocol.v236.game.outgoing.decoder.prot.GameServerProt

internal class UpdateZonePartialFollowsV2Encoder : MessageEncoder<GameServerProt, UpdateZonePartialFollowsV2> {
    override val prot: GameServerProt = GameServerProt.UPDATE_ZONE_PARTIAL_FOLLOWS_V2

    override fun encode(
        buffer: JagByteBuf,
        message: UpdateZonePartialFollowsV2,
    ) {
        buffer.p1Alt2(message.level)
        buffer.p1Alt1(message.zoneX)
        buffer.p1Alt1(message.zoneZ)
    }
}

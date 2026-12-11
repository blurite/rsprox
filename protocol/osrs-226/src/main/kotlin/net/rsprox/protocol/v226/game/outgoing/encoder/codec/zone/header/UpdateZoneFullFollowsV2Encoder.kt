package net.rsprox.protocol.v226.game.outgoing.encoder.codec.zone.header

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.zone.header.UpdateZoneFullFollowsV2
import net.rsprox.protocol.v226.game.outgoing.decoder.prot.GameServerProt

internal class UpdateZoneFullFollowsV2Encoder : MessageEncoder<GameServerProt, UpdateZoneFullFollowsV2> {
    override val prot: GameServerProt = GameServerProt.UPDATE_ZONE_FULL_FOLLOWS_V2

    override fun encode(
        buffer: JagByteBuf,
        message: UpdateZoneFullFollowsV2,
    ) {
        buffer.p1Alt1(message.level)
        buffer.p1Alt2(message.zoneZ)
        buffer.p1Alt2(message.zoneX)
    }
}

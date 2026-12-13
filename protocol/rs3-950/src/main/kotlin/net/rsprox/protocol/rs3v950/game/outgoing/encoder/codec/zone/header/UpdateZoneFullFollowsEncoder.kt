package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.zone.header

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.header.UpdateZoneFullFollows
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class UpdateZoneFullFollowsEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, UpdateZoneFullFollows> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateZoneFullFollows,
    ) {
        buffer.p1Alt1(message.level)
        buffer.p1(message.zoneX)
        buffer.p1(message.zoneZ)
    }
}

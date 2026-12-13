package net.rsprox.protocol.rs3v952.game.outgoing.encoder.codec.zone.header

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.header.UpdateZoneFullFollows
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt

internal class UpdateZoneFullFollowsEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, UpdateZoneFullFollows> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateZoneFullFollows,
    ) {
        buffer.p1Alt3(message.level)
        buffer.p1Alt1(message.zoneX)
        buffer.p1Alt2(message.zoneZ)
    }
}

package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.zone.header

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.header.UpdateZonePartialFollows
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class UpdateZonePartialFollowsEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, UpdateZonePartialFollows> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateZonePartialFollows,
    ) {
        buffer.p1(message.zoneZ)
        buffer.p1Alt2(message.zoneX)
        buffer.p1Alt1(message.level)
    }
}

package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.zone.header

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.header.UpdateZonePartialFollows
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class UpdateZonePartialFollowsEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, UpdateZonePartialFollows> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateZonePartialFollows,
    ) {
        buffer.p1Alt1(message.zoneX)
        buffer.p1Alt1(message.zoneZ)
        buffer.p1Alt1(message.level)
    }
}

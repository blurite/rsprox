package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.LoyaltyUpdate
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class LoyaltyUpdateEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, LoyaltyUpdate> {
    override fun encode(
        buffer: JagByteBuf,
        message: LoyaltyUpdate,
    ) {
        buffer.p4Alt1(message.loyaltyPoints)
    }
}

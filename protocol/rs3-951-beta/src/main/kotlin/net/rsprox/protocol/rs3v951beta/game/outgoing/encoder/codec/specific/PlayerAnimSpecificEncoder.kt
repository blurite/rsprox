package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.PlayerAnimSpecific
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class PlayerAnimSpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, PlayerAnimSpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: PlayerAnimSpecific,
    ) {
        buffer.p4(message.stationary)
        buffer.p4(message.crawl)
        buffer.p4(message.walk)
        buffer.p4(message.run)
        buffer.p1Alt2(message.delay)
    }
}

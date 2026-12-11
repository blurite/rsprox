package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.PlayerAnimSpecific
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class PlayerAnimSpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, PlayerAnimSpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: PlayerAnimSpecific,
    ) {
        buffer.p4Alt1(message.stationary)
        buffer.p4Alt1(message.crawl)
        buffer.p4Alt1(message.walk)
        buffer.p4Alt1(message.run)
        buffer.p1Alt3(message.delay)
    }
}

package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.PlayerAnimSpecific
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class PlayerAnimSpecificEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, PlayerAnimSpecific> {
    override fun encode(
        buffer: JagByteBuf,
        message: PlayerAnimSpecific,
    ) {
        buffer.p1Alt3(message.delay)
        buffer.p4Alt3(message.stationary)
        buffer.p4Alt3(message.crawl)
        buffer.p4Alt3(message.walk)
        buffer.p4Alt3(message.run)
    }
}

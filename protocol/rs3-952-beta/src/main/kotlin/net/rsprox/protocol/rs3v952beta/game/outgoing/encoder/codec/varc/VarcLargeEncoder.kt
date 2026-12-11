package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.varc

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcLarge
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class VarcLargeEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, VarcLarge> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarcLarge,
    ) {
        buffer.p2Alt1(message.id)
        buffer.p4Alt2(message.value)
    }
}

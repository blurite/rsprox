package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.varc

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcLarge
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class VarcLargeEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, VarcLarge> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarcLarge,
    ) {
        buffer.p4Alt1(message.value)
        buffer.p2Alt2(message.id)
    }
}

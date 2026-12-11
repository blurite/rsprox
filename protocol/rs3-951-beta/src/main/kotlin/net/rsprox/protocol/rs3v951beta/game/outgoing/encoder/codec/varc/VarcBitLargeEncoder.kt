package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.varc

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcBitLarge
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class VarcBitLargeEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, VarcBitLarge> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarcBitLarge,
    ) {
        buffer.p2(message.id)
        buffer.p4(message.value)
    }
}

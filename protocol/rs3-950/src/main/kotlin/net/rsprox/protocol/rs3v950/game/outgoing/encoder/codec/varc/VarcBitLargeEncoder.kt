package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.varc

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcBitLarge
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class VarcBitLargeEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, VarcBitLarge> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarcBitLarge,
    ) {
        buffer.p4Alt1(message.value)
        buffer.p2Alt2(message.id)
    }
}

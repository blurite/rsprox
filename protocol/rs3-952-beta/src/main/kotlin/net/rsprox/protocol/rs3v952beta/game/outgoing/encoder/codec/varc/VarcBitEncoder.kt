package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.varc

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pVarIntLE
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcBit
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class VarcBitEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, VarcBit> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarcBit,
    ) {
        buffer.pVarIntLE(message.id)
        buffer.pVarIntLE(message.value)
    }
}

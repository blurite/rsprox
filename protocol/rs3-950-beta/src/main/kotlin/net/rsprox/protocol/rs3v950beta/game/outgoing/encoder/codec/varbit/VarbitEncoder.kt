package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.varbit

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pVarIntLE
import net.rsprox.protocol.rs3.game.outgoing.model.varbit.Varbit
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class VarbitEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, Varbit> {
    override fun encode(
        buffer: JagByteBuf,
        message: Varbit,
    ) {
        buffer.pVarIntLE(message.id)
        buffer.pVarIntLE(message.value)
    }
}

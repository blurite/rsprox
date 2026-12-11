package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.varbit

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varbit.VarbitLarge
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class VarbitLargeEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, VarbitLarge> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarbitLarge,
    ) {
        buffer.p2Alt1(message.id)
        buffer.p4(message.value)
    }
}

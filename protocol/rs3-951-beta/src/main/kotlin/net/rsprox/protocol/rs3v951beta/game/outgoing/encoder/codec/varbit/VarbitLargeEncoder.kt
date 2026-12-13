package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.varbit

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varbit.VarbitLarge
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class VarbitLargeEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, VarbitLarge> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarbitLarge,
    ) {
        buffer.p2Alt3(message.id)
        buffer.p4Alt2(message.value)
    }
}

package net.rsprox.protocol.rs3v952.game.outgoing.encoder.codec.varbit

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varbit.VarbitSmall
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt

internal class VarbitSmallEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, VarbitSmall> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarbitSmall,
    ) {
        buffer.p2(message.id)
        buffer.p1(message.value)
    }
}

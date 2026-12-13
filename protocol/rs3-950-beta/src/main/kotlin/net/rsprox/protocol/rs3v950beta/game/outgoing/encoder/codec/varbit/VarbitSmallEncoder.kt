package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.varbit

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varbit.VarbitSmall
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class VarbitSmallEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, VarbitSmall> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarbitSmall,
    ) {
        buffer.p1Alt2(message.value)
        buffer.p2Alt3(message.id)
    }
}

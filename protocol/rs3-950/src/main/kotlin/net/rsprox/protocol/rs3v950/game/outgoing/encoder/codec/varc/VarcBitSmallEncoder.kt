package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.varc

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcBitSmall
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class VarcBitSmallEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, VarcBitSmall> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarcBitSmall,
    ) {
        buffer.p1Alt3(message.value)
        buffer.p2(message.id)
    }
}

package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.varc

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcLong
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class VarcLongEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, VarcLong> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarcLong,
    ) {
        buffer.p8Alt2(message.value)
        buffer.p2Alt3(message.id)
    }
}

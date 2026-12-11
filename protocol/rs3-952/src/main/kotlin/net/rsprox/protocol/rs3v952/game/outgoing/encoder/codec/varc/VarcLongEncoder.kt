package net.rsprox.protocol.rs3v952.game.outgoing.encoder.codec.varc

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcLong
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt

internal class VarcLongEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, VarcLong> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarcLong,
    ) {
        buffer.p2Alt3(message.id)
        buffer.p8Alt3(message.value)
    }
}

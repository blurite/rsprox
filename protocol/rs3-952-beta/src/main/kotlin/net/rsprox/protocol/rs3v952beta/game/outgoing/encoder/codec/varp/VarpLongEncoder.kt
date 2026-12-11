package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.varp

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varp.VarpLong
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class VarpLongEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, VarpLong> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarpLong,
    ) {
        buffer.p8Alt1(message.value)
        buffer.p2Alt2(message.id)
    }
}

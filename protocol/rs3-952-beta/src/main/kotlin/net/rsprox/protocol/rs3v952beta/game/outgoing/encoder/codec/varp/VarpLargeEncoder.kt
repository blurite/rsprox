package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.varp

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varp.VarpLarge
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class VarpLargeEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, VarpLarge> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarpLarge,
    ) {
        buffer.p4(message.value)
        buffer.p2Alt2(message.id)
    }
}

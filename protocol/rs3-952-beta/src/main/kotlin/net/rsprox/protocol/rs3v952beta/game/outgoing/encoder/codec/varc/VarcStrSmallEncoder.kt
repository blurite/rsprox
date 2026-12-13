package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.varc

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcStrSmall
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class VarcStrSmallEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, VarcStrSmall> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarcStrSmall,
    ) {
        buffer.pjstr(message.value)
        buffer.p2Alt3(message.id)
    }
}

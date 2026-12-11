package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.varc

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcSmall
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class VarcSmallEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, VarcSmall> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarcSmall,
    ) {
        buffer.p2Alt1(message.id)
        buffer.p1Alt2(message.value)
    }
}

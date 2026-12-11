package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.varc

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varc.VarcStrLarge
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt

internal class VarcStrLargeEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, VarcStrLarge> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarcStrLarge,
    ) {
        buffer.p2Alt1(message.id)
        buffer.pjstr(message.value)
    }
}

package net.rsprox.protocol.v235.game.outgoing.encoder.codec.varp

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.varp.VarpLarge
import net.rsprox.protocol.v235.game.outgoing.decoder.prot.GameServerProt

internal class VarpLargeEncoder : MessageEncoder<GameServerProt, VarpLarge> {
    override val prot: GameServerProt = GameServerProt.VARP_LARGE

    override fun encode(
        buffer: JagByteBuf,
        message: VarpLarge,
    ) {
        buffer.p2Alt1(message.id)
        buffer.p4Alt3(message.value)
    }
}

package net.rsprox.protocol.v241.game.outgoing.encoder.codec.varp

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.varp.VarpLong
import net.rsprox.protocol.v241.game.outgoing.decoder.prot.GameServerProt

internal class VarpLongEncoder : MessageEncoder<GameServerProt, VarpLong> {
    override val prot: GameServerProt = GameServerProt.VARP_LONG

    override fun encode(
        buffer: JagByteBuf,
        message: VarpLong,
    ) {
        buffer.p8Alt3(message.value)
        buffer.p2(message.id)
    }
}

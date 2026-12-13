package net.rsprox.protocol.v232.game.outgoing.encoder.codec.varp

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.varp.VarpSmall
import net.rsprox.protocol.v232.game.outgoing.decoder.prot.GameServerProt

internal class VarpSmallEncoder : MessageEncoder<GameServerProt, VarpSmall> {
    override val prot: GameServerProt = GameServerProt.VARP_SMALL

    override fun encode(
        buffer: JagByteBuf,
        message: VarpSmall,
    ) {
        buffer.p2(message.id)
        buffer.p1Alt3(message.value)
    }
}

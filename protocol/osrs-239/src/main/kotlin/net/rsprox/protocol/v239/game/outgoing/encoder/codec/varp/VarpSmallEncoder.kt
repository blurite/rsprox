package net.rsprox.protocol.v239.game.outgoing.encoder.codec.varp

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.varp.VarpSmall
import net.rsprox.protocol.v239.game.outgoing.decoder.prot.GameServerProt

internal class VarpSmallEncoder : MessageEncoder<GameServerProt, VarpSmall> {
    override val prot: GameServerProt = GameServerProt.VARP_SMALL

    override fun encode(
        buffer: JagByteBuf,
        message: VarpSmall,
    ) {
        buffer.p1Alt1(message.value)
        buffer.p2Alt3(message.id)
    }
}

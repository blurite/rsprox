package net.rsprox.protocol.rs3v952.game.outgoing.encoder.codec.varp

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varp.VarpSmall
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt

internal class VarpSmallEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, VarpSmall> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarpSmall,
    ) {
        buffer.p1Alt3(message.value)
        buffer.p2(message.id)
    }
}

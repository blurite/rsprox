package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.varp

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.varp.VarpSmall
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class VarpSmallEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, VarpSmall> {
    override fun encode(
        buffer: JagByteBuf,
        message: VarpSmall,
    ) {
        buffer.p1Alt2(message.value)
        buffer.p2Alt1(message.id)
    }
}

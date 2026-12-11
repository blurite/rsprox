package net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.LocSelectSubmit
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt

internal class LocSelectSubmitEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, LocSelectSubmit> {
    override fun encode(
        buffer: JagByteBuf,
        message: LocSelectSubmit,
    ) {
        buffer.p4Alt3(message.packedCoordinate)
        buffer.p1(message.cursorStyle)
    }
}

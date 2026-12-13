package net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.FaceSquare
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt

internal class FaceSquareEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, FaceSquare> {
    override fun encode(
        buffer: JagByteBuf,
        message: FaceSquare,
    ) {
        buffer.p2Alt1(message.x)
        buffer.p2Alt3(message.z)
    }
}

package net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.ClickWorldMap
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt

internal class ClickWorldMapEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, ClickWorldMap> {
    override fun encode(
        buffer: JagByteBuf,
        message: ClickWorldMap,
    ) {
        buffer.p4Alt1(message.packedCoordinate)
    }
}

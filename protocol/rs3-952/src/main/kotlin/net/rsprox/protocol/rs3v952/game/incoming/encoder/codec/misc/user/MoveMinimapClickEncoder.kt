package net.rsprox.protocol.rs3v952.game.incoming.encoder.codec.misc.user

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.encoder.codec.misc.user.writeMinimapClickTail
import net.rsprox.protocol.rs3.game.incoming.model.misc.user.MoveMinimapClick
import net.rsprox.protocol.rs3v952.game.incoming.decoder.prot.GameClientProt

internal class MoveMinimapClickEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, MoveMinimapClick> {
    override fun encode(
        buffer: JagByteBuf,
        message: MoveMinimapClick,
    ) {
        buffer.p1Alt3(message.keyCombination)
        buffer.p2Alt2(message.z)
        buffer.p2Alt1(message.x)
        buffer.writeMinimapClickTail(message)
    }
}

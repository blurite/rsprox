package net.rsprox.protocol.v225.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPosition
import net.rsprox.protocol.v225.game.outgoing.decoder.prot.GameServerProt

internal class IfSetPositionEncoder : MessageEncoder<GameServerProt, IfSetPosition> {
    override val prot: GameServerProt = GameServerProt.IF_SETPOSITION

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetPosition,
    ) {
        buffer.p2Alt1(message.y)
        buffer.p4Alt2(message.combinedId.combinedId)
        buffer.p2Alt2(message.x)
    }
}

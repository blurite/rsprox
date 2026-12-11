package net.rsprox.protocol.v243.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetPosition
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt

internal class IfSetPositionEncoder : MessageEncoder<GameServerProt, IfSetPosition> {
    override val prot: GameServerProt = GameServerProt.IF_SETPOSITION

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetPosition,
    ) {
        buffer.p2Alt1(message.x)
        buffer.p4Alt1(message.combinedId.combinedId)
        buffer.p2Alt3(message.y)
    }
}

package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPosition
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetPositionEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetPosition> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetPosition,
    ) {
        buffer.p2(message.x)
        buffer.p4Alt3(message.combinedId.combinedId)
        buffer.p2Alt3(message.y)
    }
}

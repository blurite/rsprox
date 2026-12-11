package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetPosition
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt

internal class IfSetPositionEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetPosition> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetPosition,
    ) {
        buffer.p2Alt3(message.x)
        buffer.p4(message.combinedId.combinedId)
        buffer.p2Alt3(message.y)
    }
}

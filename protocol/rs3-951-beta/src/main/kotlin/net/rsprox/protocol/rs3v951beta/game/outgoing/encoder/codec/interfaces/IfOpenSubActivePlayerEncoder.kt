package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.writeReservedBytes
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActivePlayer
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenSubActivePlayerEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfOpenSubActivePlayer> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenSubActivePlayer,
    ) {
        require(message.reserved.size == 16) { "Incorrect reserved interface payload size" }
        buffer.p2Alt3(message.playerIndex)
        buffer.writeReservedBytes(message.reserved, offset = 0, length = 4)
        buffer.p1(message.layer)
        buffer.writeReservedBytes(message.reserved, offset = 4, length = 8)
        buffer.p4Alt1(message.destinationCombinedId.combinedId)
        buffer.writeReservedBytes(message.reserved, offset = 12, length = 4)
        buffer.p2Alt2(message.interfaceId)
    }
}

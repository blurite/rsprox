package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.writeReservedBytes
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActivePlayer
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenSubActivePlayerEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfOpenSubActivePlayer> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenSubActivePlayer,
    ) {
        require(message.reserved.size == 16) { "Incorrect reserved interface payload size" }
        buffer.writeReservedBytes(message.reserved, offset = 0, length = 4)
        buffer.p2(message.interfaceId)
        buffer.writeReservedBytes(message.reserved, offset = 4, length = 12)
        buffer.p2Alt2(message.playerIndex)
        buffer.p1Alt3(message.layer)
        buffer.p4(message.destinationCombinedId.combinedId)
    }
}

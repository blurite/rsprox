package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.writeReservedBytes
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveLoc
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenSubActiveLocEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfOpenSubActiveLoc> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenSubActiveLoc,
    ) {
        require(message.reserved.size == 16) { "Incorrect reserved interface payload size" }
        buffer.p4(message.locId)
        buffer.p4Alt1(message.coord)
        buffer.writeReservedBytes(message.reserved, offset = 0, length = 4)
        buffer.p4(message.destinationCombinedId.combinedId)
        buffer.writeReservedBytes(message.reserved, offset = 4, length = 8)
        buffer.p2(message.interfaceId)
        buffer.writeReservedBytes(message.reserved, offset = 12, length = 4)
        buffer.p1Alt3((message.shape shl 2) or message.rotation)
        buffer.p1(message.layer)
    }
}

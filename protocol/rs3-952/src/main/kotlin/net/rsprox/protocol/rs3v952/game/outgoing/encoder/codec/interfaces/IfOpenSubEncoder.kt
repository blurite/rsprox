package net.rsprox.protocol.rs3v952.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.writeReservedBytes
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSub
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenSubEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfOpenSub> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenSub,
    ) {
        require(message.reserved.size == 16) { "Incorrect reserved interface payload size" }
        buffer.writeReservedBytes(message.reserved, offset = 0, length = 4)
        buffer.p2Alt2(message.childId)
        buffer.writeReservedBytes(message.reserved, offset = 4, length = 4)
        buffer.p1(message.layer)
        buffer.p4Alt3(message.destinationCombinedId.combinedId)
        buffer.writeReservedBytes(message.reserved, offset = 8, length = 8)
    }
}

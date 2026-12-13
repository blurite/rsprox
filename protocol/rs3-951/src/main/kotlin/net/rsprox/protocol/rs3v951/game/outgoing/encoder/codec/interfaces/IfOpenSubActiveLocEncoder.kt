package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.writeReservedBytes
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveLoc
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenSubActiveLocEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfOpenSubActiveLoc> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenSubActiveLoc,
    ) {
        require(message.reserved.size == 16) { "Incorrect reserved interface payload size" }
        buffer.p2Alt1(message.interfaceId)
        buffer.p4Alt3(message.destinationCombinedId.combinedId)
        buffer.writeReservedBytes(message.reserved, offset = 0, length = 8)
        buffer.p1Alt2((message.shape shl 2) or message.rotation)
        buffer.p4(message.coord)
        buffer.writeReservedBytes(message.reserved, offset = 8, length = 4)
        buffer.p4Alt3(message.locId)
        buffer.p1(message.layer)
        buffer.writeReservedBytes(message.reserved, offset = 12, length = 4)
    }
}

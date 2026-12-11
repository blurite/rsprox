package net.rsprox.protocol.rs3v952.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.writeReservedBytes
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveLoc
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt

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
        buffer.writeReservedBytes(message.reserved, offset = 0, length = 16)
        buffer.p2Alt3(message.interfaceId)
        buffer.p4Alt2(message.destinationCombinedId.combinedId)
        buffer.p1((message.shape shl 2) or message.rotation)
        buffer.p1Alt3(message.layer)
    }
}

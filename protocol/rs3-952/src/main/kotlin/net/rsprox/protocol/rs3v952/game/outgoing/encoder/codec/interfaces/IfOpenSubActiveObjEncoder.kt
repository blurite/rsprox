package net.rsprox.protocol.rs3v952.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.writeReservedBytes
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveObj
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenSubActiveObjEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfOpenSubActiveObj> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenSubActiveObj,
    ) {
        require(message.reserved.size == 16) { "Incorrect reserved interface payload size" }
        buffer.p2Alt2(message.interfaceId)
        buffer.p1(message.layer)
        buffer.p3Alt2(message.objId)
        buffer.writeReservedBytes(message.reserved, offset = 0, length = 8)
        buffer.p4Alt3(message.destinationCombinedId.combinedId)
        buffer.p4(message.coord)
        buffer.writeReservedBytes(message.reserved, offset = 8, length = 8)
    }
}

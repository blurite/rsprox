package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.writeReservedBytes
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveObj
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenSubActiveObjEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfOpenSubActiveObj> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenSubActiveObj,
    ) {
        require(message.reserved.size == 16) { "Incorrect reserved interface payload size" }
        buffer.p1Alt3(message.layer)
        buffer.writeReservedBytes(message.reserved, offset = 0, length = 8)
        buffer.p2Alt1(message.interfaceId)
        buffer.writeReservedBytes(message.reserved, offset = 8, length = 4)
        buffer.p3Alt1(message.objId)
        buffer.p4Alt1(message.destinationCombinedId.combinedId)
        buffer.writeReservedBytes(message.reserved, offset = 12, length = 4)
        buffer.p4Alt1(message.coord)
    }
}

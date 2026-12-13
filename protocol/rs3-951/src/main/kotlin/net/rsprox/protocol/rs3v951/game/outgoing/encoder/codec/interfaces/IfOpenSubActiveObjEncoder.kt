package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.writeReservedBytes
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveObj
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenSubActiveObjEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfOpenSubActiveObj> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenSubActiveObj,
    ) {
        require(message.reserved.size == 16) { "Incorrect reserved interface payload size" }
        buffer.writeReservedBytes(message.reserved, offset = 0, length = 4)
        buffer.p4(message.coord)
        buffer.writeReservedBytes(message.reserved, offset = 4, length = 4)
        buffer.p3Alt1(message.objId)
        buffer.writeReservedBytes(message.reserved, offset = 8, length = 4)
        buffer.p1Alt2(message.layer)
        buffer.writeReservedBytes(message.reserved, offset = 12, length = 4)
        buffer.p2Alt1(message.interfaceId)
        buffer.p4(message.destinationCombinedId.combinedId)
    }
}

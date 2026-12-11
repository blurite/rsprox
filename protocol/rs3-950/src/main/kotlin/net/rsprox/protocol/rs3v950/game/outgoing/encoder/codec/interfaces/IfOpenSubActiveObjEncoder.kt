package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveObj
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenSubActiveObjEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfOpenSubActiveObj> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenSubActiveObj,
    ) {
        buffer.p2Alt2(message.interfaceId)
        buffer.p4Alt3(requireNotNull(message.xtea0))
        buffer.p3Alt3(message.objId)
        buffer.p1(message.layer)
        buffer.p4Alt2(message.destinationCombinedId.combinedId)
        buffer.p4(requireNotNull(message.xtea1))
        buffer.p4Alt2(message.coord)
        buffer.p4Alt1(requireNotNull(message.xtea2))
        buffer.p4Alt1(requireNotNull(message.xtea3))
    }
}

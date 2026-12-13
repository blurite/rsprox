package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveLoc
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenSubActiveLocEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfOpenSubActiveLoc> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenSubActiveLoc,
    ) {
        buffer.p1((message.shape shl 2) or message.rotation)
        buffer.p4Alt3(message.destinationCombinedId.combinedId)
        buffer.p4Alt2(requireNotNull(message.xtea0))
        buffer.p1Alt1(message.layer)
        buffer.p4Alt2(message.coord)
        buffer.p4(message.locId)
        buffer.p4Alt2(requireNotNull(message.xtea1))
        buffer.p2Alt2(message.interfaceId)
        buffer.p4Alt3(requireNotNull(message.xtea2))
        buffer.p4Alt1(requireNotNull(message.xtea3))
    }
}

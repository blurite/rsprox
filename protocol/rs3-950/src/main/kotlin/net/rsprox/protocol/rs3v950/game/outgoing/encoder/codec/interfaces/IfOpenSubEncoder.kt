package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSub
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class IfOpenSubEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfOpenSub> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfOpenSub,
    ) {
        buffer.p4(message.destinationCombinedId.combinedId)
        buffer.p4Alt2(requireNotNull(message.xtea0))
        buffer.p4Alt3(requireNotNull(message.xtea1))
        buffer.p4Alt3(requireNotNull(message.xtea2))
        buffer.p2Alt3(message.childId)
        buffer.p1Alt3(message.layer)
        buffer.p4Alt2(requireNotNull(message.xtea3))
    }
}

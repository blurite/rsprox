package net.rsprox.protocol.rs3v952.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetRecol
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt

internal class IfSetRecolEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetRecol> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetRecol,
    ) {
        buffer.p1(message.index)
        buffer.p2Alt3(message.destination)
        buffer.p2Alt3(message.source)
        buffer.p4Alt3(message.combinedId.combinedId)
    }
}

package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetRecol
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetRecolEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetRecol> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetRecol,
    ) {
        buffer.p4Alt1(message.combinedId.combinedId)
        buffer.p2Alt1(message.destination)
        buffer.p2Alt2(message.source)
        buffer.p1Alt1(message.index)
    }
}

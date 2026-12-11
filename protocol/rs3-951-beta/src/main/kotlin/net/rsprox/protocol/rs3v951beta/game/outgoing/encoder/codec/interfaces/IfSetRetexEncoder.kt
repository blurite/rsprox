package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetRetex
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetRetexEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetRetex> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetRetex,
    ) {
        buffer.p2(message.destination)
        buffer.p2(message.source)
        buffer.p4Alt1(message.combinedId.combinedId)
        buffer.p1(message.index)
    }
}

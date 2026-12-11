package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetRetex
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt

internal class IfSetRetexEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetRetex> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetRetex,
    ) {
        buffer.p2(message.source)
        buffer.p1Alt3(message.index)
        buffer.p2Alt2(message.destination)
        buffer.p4(message.combinedId.combinedId)
    }
}

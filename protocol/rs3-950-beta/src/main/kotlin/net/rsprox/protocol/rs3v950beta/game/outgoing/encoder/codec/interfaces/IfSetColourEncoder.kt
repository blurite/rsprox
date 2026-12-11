package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetColour
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetColourEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetColour> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetColour,
    ) {
        buffer.p2Alt1(message.packedColor)
        buffer.p4Alt3(message.combinedId.combinedId)
    }
}

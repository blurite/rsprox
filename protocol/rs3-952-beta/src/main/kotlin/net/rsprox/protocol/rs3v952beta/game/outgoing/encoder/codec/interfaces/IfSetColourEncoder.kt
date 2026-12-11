package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetColour
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetColourEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetColour> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetColour,
    ) {
        buffer.p2Alt3(message.packedColor)
        buffer.p4(message.combinedId.combinedId)
    }
}

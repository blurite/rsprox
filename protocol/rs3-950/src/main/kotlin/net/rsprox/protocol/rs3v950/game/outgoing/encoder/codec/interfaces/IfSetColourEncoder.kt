package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetColour
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class IfSetColourEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetColour> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetColour,
    ) {
        buffer.p4Alt2(message.combinedId.combinedId)
        buffer.p2Alt2(message.packedColor)
    }
}

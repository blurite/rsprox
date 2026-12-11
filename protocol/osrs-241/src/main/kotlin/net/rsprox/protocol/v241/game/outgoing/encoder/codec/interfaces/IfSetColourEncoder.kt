package net.rsprox.protocol.v241.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetColour
import net.rsprox.protocol.v241.game.outgoing.decoder.prot.GameServerProt

internal class IfSetColourEncoder : MessageEncoder<GameServerProt, IfSetColour> {
    override val prot: GameServerProt = GameServerProt.IF_SETCOLOUR

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetColour,
    ) {
        buffer.p4Alt3(message.combinedId.combinedId)
        buffer.p2Alt2(message.colour15BitPacked)
    }
}

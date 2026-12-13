package net.rsprox.protocol.v240.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetColour
import net.rsprox.protocol.v240.game.outgoing.decoder.prot.GameServerProt

internal class IfSetColourEncoder : MessageEncoder<GameServerProt, IfSetColour> {
    override val prot: GameServerProt = GameServerProt.IF_SETCOLOUR

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetColour,
    ) {
        buffer.p2Alt3(message.colour15BitPacked)
        buffer.p4Alt1(message.combinedId.combinedId)
    }
}

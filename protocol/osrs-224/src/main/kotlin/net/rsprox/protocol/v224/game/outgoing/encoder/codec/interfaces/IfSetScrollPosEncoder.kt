package net.rsprox.protocol.v224.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetScrollPos
import net.rsprox.protocol.v224.game.outgoing.decoder.prot.GameServerProt

internal class IfSetScrollPosEncoder : MessageEncoder<GameServerProt, IfSetScrollPos> {
    override val prot: GameServerProt = GameServerProt.IF_SETSCROLLPOS

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetScrollPos,
    ) {
        buffer.p4Alt3(message.combinedId.combinedId)
        buffer.p2Alt3(message.scrollPos)
    }
}

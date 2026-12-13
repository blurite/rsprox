package net.rsprox.protocol.v225.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetHide
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v225.game.outgoing.decoder.prot.GameServerProt

internal class IfSetHideEncoder : MessageEncoder<GameServerProt, IfSetHide> {
    override val prot: GameServerProt = GameServerProt.IF_SETHIDE

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetHide,
    ) {
        buffer.p1Alt3(message.hidden.toInt())
        buffer.p4Alt2(message.combinedId.combinedId)
    }
}

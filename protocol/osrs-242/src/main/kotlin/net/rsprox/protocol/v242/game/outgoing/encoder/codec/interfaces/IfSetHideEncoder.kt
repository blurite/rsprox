package net.rsprox.protocol.v242.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetHide
import net.rsprox.protocol.toInt
import net.rsprox.protocol.v242.game.outgoing.decoder.prot.GameServerProt

internal class IfSetHideEncoder : MessageEncoder<GameServerProt, IfSetHide> {
    override val prot: GameServerProt = GameServerProt.IF_SETHIDE

    override fun encode(
        buffer: JagByteBuf,
        message: IfSetHide,
    ) {
        buffer.p1Alt1(message.hidden.toInt())
        buffer.p4Alt3(message.combinedId.combinedId)
    }
}

package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetHide
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.toInt

internal class IfSetHideEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetHide> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetHide,
    ) {
        buffer.p4Alt1(message.combinedId.combinedId)
        buffer.p1Alt2(message.hidden.toInt())
    }
}

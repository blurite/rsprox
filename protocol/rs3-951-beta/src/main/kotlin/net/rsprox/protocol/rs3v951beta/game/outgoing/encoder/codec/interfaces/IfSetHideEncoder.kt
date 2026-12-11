package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetHide
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.toInt

internal class IfSetHideEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetHide> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetHide,
    ) {
        buffer.p4(message.combinedId.combinedId)
        buffer.p1Alt2(message.hidden.toInt())
    }
}

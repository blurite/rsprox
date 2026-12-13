package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetTextAntiMacro
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.toInt

internal class IfSetTextAntiMacroEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetTextAntiMacro> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetTextAntiMacro,
    ) {
        buffer.p4Alt2(message.combinedId.combinedId)
        buffer.p1Alt3(message.enabled.toInt())
    }
}

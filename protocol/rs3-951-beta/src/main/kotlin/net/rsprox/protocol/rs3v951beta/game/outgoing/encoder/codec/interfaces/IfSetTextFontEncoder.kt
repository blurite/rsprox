package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetTextFont
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class IfSetTextFontEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetTextFont> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetTextFont,
    ) {
        buffer.p4Alt3(message.fontId)
        buffer.p4Alt3(message.combinedId.combinedId)
    }
}

package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetTextFont
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class IfSetTextFontEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetTextFont> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetTextFont,
    ) {
        buffer.p4Alt2(message.combinedId.combinedId)
        buffer.p4Alt3(message.fontId)
    }
}

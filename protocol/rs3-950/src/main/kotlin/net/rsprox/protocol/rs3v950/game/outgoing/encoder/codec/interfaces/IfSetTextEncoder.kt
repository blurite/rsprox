package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetText
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class IfSetTextEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, IfSetText> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfSetText,
    ) {
        buffer.p4(message.combinedId.combinedId)
        buffer.pjstr(message.text)
    }
}

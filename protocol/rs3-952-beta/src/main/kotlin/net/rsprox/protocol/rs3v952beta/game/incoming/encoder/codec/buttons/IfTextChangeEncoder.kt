package net.rsprox.protocol.rs3v952beta.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfTextChange
import net.rsprox.protocol.rs3v952beta.game.incoming.decoder.prot.GameClientProt

internal class IfTextChangeEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, IfTextChange> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfTextChange,
    ) {
        buffer.p2Alt3(message.sub)
        buffer.p4Alt3(message.combinedId)
        buffer.pStringCp1252(message.text)
    }
}

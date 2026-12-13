package net.rsprox.protocol.rs3v952.game.incoming.encoder.codec.buttons

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.buttons.IfTextChange
import net.rsprox.protocol.rs3v952.game.incoming.decoder.prot.GameClientProt

internal class IfTextChangeEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, IfTextChange> {
    override fun encode(
        buffer: JagByteBuf,
        message: IfTextChange,
    ) {
        buffer.p4Alt2(message.combinedId)
        buffer.pStringCp1252(message.text)
        buffer.p2Alt1(message.sub)
    }
}

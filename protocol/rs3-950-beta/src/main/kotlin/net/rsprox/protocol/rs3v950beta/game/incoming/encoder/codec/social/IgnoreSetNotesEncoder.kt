package net.rsprox.protocol.rs3v950beta.game.incoming.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.social.IgnoreSetNotes
import net.rsprox.protocol.rs3v950beta.game.incoming.decoder.prot.GameClientProt

internal class IgnoreSetNotesEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, IgnoreSetNotes> {
    override fun encode(
        buffer: JagByteBuf,
        message: IgnoreSetNotes,
    ) {
        buffer.pStringCp1252(message.name)
        buffer.pStringCp1252(message.note)
    }
}

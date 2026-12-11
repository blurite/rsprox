package net.rsprox.protocol.rs3.game.incoming.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.social.FriendSetNotes

@Consistent
public class FriendSetNotesEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, FriendSetNotes> {
    override fun encode(
        buffer: JagByteBuf,
        message: FriendSetNotes,
    ) {
        buffer.pStringCp1252(message.name)
        buffer.pStringCp1252(message.note)
    }
}

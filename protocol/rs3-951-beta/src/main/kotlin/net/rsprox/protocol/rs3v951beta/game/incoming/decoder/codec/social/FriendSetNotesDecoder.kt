package net.rsprox.protocol.rs3v951beta.game.incoming.decoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.buffer.gStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.social.FriendSetNotes
import net.rsprox.protocol.session.Session

@Consistent
internal class FriendSetNotesDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<FriendSetNotes> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): FriendSetNotes {
        val name = buffer.gStringCp1252()
        val note = buffer.gStringCp1252()
        return FriendSetNotes(
            name,
            note,
        )
    }
}

package net.rsprox.protocol.rs3.game.incoming.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.social.FriendListDel

@Consistent
public class FriendListDelEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, FriendListDel> {
    override fun encode(
        buffer: JagByteBuf,
        message: FriendListDel,
    ) {
        buffer.pStringCp1252(message.name)
    }
}

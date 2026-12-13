package net.rsprox.protocol.game.incoming.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.social.FriendListDel

@Consistent
public class FriendListDelEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, FriendListDel> {
    override fun encode(
        buffer: JagByteBuf,
        message: FriendListDel,
    ) {
        buffer.pjstr(message.name)
    }
}

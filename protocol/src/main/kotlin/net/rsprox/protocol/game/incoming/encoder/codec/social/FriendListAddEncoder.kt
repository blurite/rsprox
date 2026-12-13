package net.rsprox.protocol.game.incoming.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.social.FriendListAdd

@Consistent
public class FriendListAddEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, FriendListAdd> {
    override fun encode(
        buffer: JagByteBuf,
        message: FriendListAdd,
    ) {
        buffer.pjstr(message.name)
    }
}

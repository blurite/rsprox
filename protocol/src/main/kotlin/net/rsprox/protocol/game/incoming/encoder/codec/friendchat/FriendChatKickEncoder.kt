package net.rsprox.protocol.game.incoming.encoder.codec.friendchat

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.friendchat.FriendChatKick

@Consistent
public class FriendChatKickEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, FriendChatKick> {
    override fun encode(
        buffer: JagByteBuf,
        message: FriendChatKick,
    ) {
        buffer.pjstr(message.name)
    }
}

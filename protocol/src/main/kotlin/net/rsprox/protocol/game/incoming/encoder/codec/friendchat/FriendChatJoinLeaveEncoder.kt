package net.rsprox.protocol.game.incoming.encoder.codec.friendchat

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.friendchat.FriendChatJoinLeave

@Consistent
public class FriendChatJoinLeaveEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, FriendChatJoinLeave> {
    override fun encode(
        buffer: JagByteBuf,
        message: FriendChatJoinLeave,
    ) {
        message.name?.let { buffer.pjstr(it) }
    }
}

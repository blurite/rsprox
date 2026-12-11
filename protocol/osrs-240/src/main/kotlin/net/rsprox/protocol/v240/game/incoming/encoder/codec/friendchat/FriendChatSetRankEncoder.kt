package net.rsprox.protocol.v240.game.incoming.encoder.codec.friendchat

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.friendchat.FriendChatSetRank
import net.rsprox.protocol.v240.game.incoming.decoder.prot.GameClientProt

internal class FriendChatSetRankEncoder : MessageEncoder<GameClientProt, FriendChatSetRank> {
    override val prot: GameClientProt = GameClientProt.FRIENDCHAT_SETRANK

    override fun encode(
        buffer: JagByteBuf,
        message: FriendChatSetRank,
    ) {
        buffer.p1Alt2(message.rank)
        buffer.pjstr(message.name)
    }
}

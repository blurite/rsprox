package net.rsprox.protocol.rs3.game.incoming.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.social.ClanJoinChatLeaveChat

@Consistent
public class ClanJoinChatLeaveChatEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, ClanJoinChatLeaveChat> {
    override fun encode(
        buffer: JagByteBuf,
        message: ClanJoinChatLeaveChat,
    ) {
        val name = message.name
        if (name != null) {
            buffer.pStringCp1252(name)
        }
    }
}

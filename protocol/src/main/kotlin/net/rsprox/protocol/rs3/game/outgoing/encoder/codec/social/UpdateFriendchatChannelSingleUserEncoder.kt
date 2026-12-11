package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.social.UpdateFriendchatChannelSingleUser
import net.rsprox.protocol.toInt

@Consistent
public class UpdateFriendchatChannelSingleUserEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateFriendchatChannelSingleUser> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateFriendchatChannelSingleUser,
    ) {
        buffer.pNameWithAlias(message.name, message.aliasFlag, message.alias)
        buffer.p2(message.world)
        buffer.p1(message.rank)
        if (message.rank != Byte.MIN_VALUE.toInt()) {
            buffer.pStringCp1252(requireNotNull(message.worldName))
        }
    }
}

package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.social.UpdateFriendlist

@Consistent
public class UpdateFriendlistEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateFriendlist> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateFriendlist,
    ) {
        for (friend in message.friends) {
            buffer.p1(friend.rename)
            buffer.pStringCp1252(friend.name)
            buffer.pStringCp1252(friend.previousName)
            buffer.p2(friend.world)
            buffer.p1(friend.rank)
            buffer.p1(friend.flags)
            if (friend.world != 0) {
                buffer.pStringCp1252(requireNotNull(friend.worldName))
                buffer.p1(requireNotNull(friend.platform))
                buffer.p4(requireNotNull(friend.worldMetadata))
            }
            buffer.pStringCp1252(friend.note)
        }
    }
}

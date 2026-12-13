package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.social.UpdateFriendchatChannelFull

@Consistent
public class UpdateFriendchatChannelFullEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, UpdateFriendchatChannelFull> {
    override fun encode(
        buffer: JagByteBuf,
        message: UpdateFriendchatChannelFull,
    ) {
        val channel = message.channel ?: return
        buffer.pNameWithAlias(channel.owner, channel.aliasFlag, channel.alias)
        buffer.pStringCp1252(channel.name)
        buffer.p1(channel.minimumKickRank)
        buffer.pSmart1or2(channel.memberCount + 1)
        if (channel.memberCount == -1) {
            require(channel.members == null) { "Member list must be absent for a metadata-only update" }
        } else {
            val members = requireNotNull(channel.members)
            require(members.size == channel.memberCount) { "Incorrect friends-chat member count" }
            for (member in members) {
                buffer.pNameWithAlias(member.name, member.aliasFlag, member.alias)
                buffer.p2(member.world)
                buffer.p1(member.rank)
                buffer.pStringCp1252(member.worldName)
            }
        }
    }
}

package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.buffer.gStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.social.UpdateFriendchatChannelFull
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class UpdateFriendchatChannelFullDecoder : ProxyMessageDecoder<UpdateFriendchatChannelFull> {
    override val prot: ClientProt = GameServerProt.UPDATE_FRIENDCHAT_CHANNEL_FULL

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): UpdateFriendchatChannelFull {
        if (!buffer.isReadable) return UpdateFriendchatChannelFull(null)
        val owner = buffer.gStringCp1252()
        val aliasFlag = buffer.g1()
        val alias = if (aliasFlag == 1) buffer.gStringCp1252() else null
        val name = buffer.gStringCp1252()
        val minimumKickRank = buffer.g1s()
        val memberCount = buffer.gSmart1or2() - 1
        require(memberCount <= buffer.readableBytes() / 6) { "Truncated friend-chat member list" }
        val members =
            if (memberCount == -1) {
                null // Preserve the existing members, unlike an empty replacement list.
            } else {
                List(memberCount) {
                    val memberName = buffer.gStringCp1252()
                    val memberAliasFlag = buffer.g1()
                    val memberAlias = if (memberAliasFlag == 1) buffer.gStringCp1252() else null
                    val world = buffer.g2()
                    val rank = buffer.g1s()
                    val worldName = buffer.gStringCp1252()
                    UpdateFriendchatChannelFull.Member(memberName, memberAliasFlag, memberAlias, world, rank, worldName)
                }
            }
        return UpdateFriendchatChannelFull(
            UpdateFriendchatChannelFull.Channel(owner, aliasFlag, alias, name, minimumKickRank, memberCount, members),
        )
    }
}

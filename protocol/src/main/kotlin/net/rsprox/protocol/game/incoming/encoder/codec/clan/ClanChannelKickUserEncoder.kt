package net.rsprox.protocol.game.incoming.encoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.clan.ClanChannelKickUser

@Consistent
public class ClanChannelKickUserEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, ClanChannelKickUser> {
    override fun encode(
        buffer: JagByteBuf,
        message: ClanChannelKickUser,
    ) {
        buffer.p1(message.clanId)
        buffer.p2(message.memberIndex)
        buffer.pjstr(message.name)
    }
}

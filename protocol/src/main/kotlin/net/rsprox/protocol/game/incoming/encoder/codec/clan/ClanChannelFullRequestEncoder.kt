package net.rsprox.protocol.game.incoming.encoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.clan.ClanChannelFullRequest

@Consistent
public class ClanChannelFullRequestEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, ClanChannelFullRequest> {
    override fun encode(
        buffer: JagByteBuf,
        message: ClanChannelFullRequest,
    ) {
        buffer.p1(message.clanId)
    }
}

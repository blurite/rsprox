package net.rsprox.protocol.game.incoming.encoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.clan.ClanSettingsFullRequest

@Consistent
public class ClanSettingsFullRequestEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, ClanSettingsFullRequest> {
    override fun encode(
        buffer: JagByteBuf,
        message: ClanSettingsFullRequest,
    ) {
        buffer.p1(message.clanId)
    }
}

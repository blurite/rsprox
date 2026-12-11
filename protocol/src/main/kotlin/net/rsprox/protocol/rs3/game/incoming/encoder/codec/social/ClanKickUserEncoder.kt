package net.rsprox.protocol.rs3.game.incoming.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.social.ClanKickUser

@Consistent
public class ClanKickUserEncoder<P : ClientProt>(
    override val prot: P,
) : MessageEncoder<P, ClanKickUser> {
    override fun encode(
        buffer: JagByteBuf,
        message: ClanKickUser,
    ) {
        buffer.pStringCp1252(message.name)
    }
}

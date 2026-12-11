package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.social.SocialNetworkLogout
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class SocialNetworkLogoutEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, SocialNetworkLogout> {
    override fun encode(
        buffer: JagByteBuf,
        message: SocialNetworkLogout,
    ) {
        buffer.pStringCp1252(message.url)
    }
}

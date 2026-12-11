package net.rsprox.protocol.game.outgoing.decoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.misc.player.AccountFlags
import net.rsprox.protocol.session.Session

@Consistent
public class AccountFlagsDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<AccountFlags> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): AccountFlags {
        val flags = buffer.g8()
        return AccountFlags(
            flags,
        )
    }
}

package net.rsprox.protocol.game.outgoing.decoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.clan.VarClanDisable
import net.rsprox.protocol.session.Session

@Consistent
public class VarClanDisableDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<VarClanDisable> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): VarClanDisable {
        return VarClanDisable
    }
}

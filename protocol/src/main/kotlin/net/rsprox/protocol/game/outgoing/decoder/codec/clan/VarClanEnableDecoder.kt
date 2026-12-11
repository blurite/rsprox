package net.rsprox.protocol.game.outgoing.decoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.clan.VarClanEnable
import net.rsprox.protocol.session.Session

@Consistent
public class VarClanEnableDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<VarClanEnable> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): VarClanEnable {
        return VarClanEnable
    }
}

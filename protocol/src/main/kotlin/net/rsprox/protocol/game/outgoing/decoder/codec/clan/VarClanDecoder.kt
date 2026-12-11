package net.rsprox.protocol.game.outgoing.decoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.clan.VarClan
import net.rsprox.protocol.session.Session

@Consistent
public class VarClanDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<VarClan> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): VarClan {
        val id = buffer.g2()
        val data = ByteArray(buffer.readableBytes())
        buffer.gdata(data)
        return VarClan(id, VarClan.UnknownVarClanData(data))
    }
}

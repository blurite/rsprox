package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.varc

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.info.npcinfo.npcMorphVariables
import net.rsprox.protocol.rs3.game.outgoing.model.varc.ResetClientVarcache
import net.rsprox.protocol.session.Session

@Consistent
public class ResetClientVarcacheDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<ResetClientVarcache> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ResetClientVarcache {
        session.npcMorphVariables().clear()
        return ResetClientVarcache
    }
}

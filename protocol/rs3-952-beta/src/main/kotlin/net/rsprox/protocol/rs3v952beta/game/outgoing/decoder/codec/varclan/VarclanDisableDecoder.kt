package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.varclan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.varclan.VarclanDisable
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class VarclanDisableDecoder : ProxyMessageDecoder<VarclanDisable> {
    override val prot: ClientProt = GameServerProt.VARCLAN_DISABLE

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): VarclanDisable {
        return VarclanDisable
    }
}

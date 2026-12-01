package net.rsprox.protocol.v227.game.incoming.decoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.locs.ExamineLoc
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v227.game.incoming.decoder.prot.GameClientProt

internal class ExamineLocDecoder : ProxyMessageDecoder<ExamineLoc> {
    override val prot: ClientProt = GameClientProt.EXAMINE_LOC

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ExamineLoc {
        val id = buffer.g2Alt1()
        return ExamineLoc(id)
    }
}

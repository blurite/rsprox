package net.rsprox.protocol.v243.game.incoming.decoder.codec.locs

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.locs.ExamineLocV2
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v243.game.incoming.decoder.prot.GameClientProt

public class ExamineLocV2Decoder : ProxyMessageDecoder<ExamineLocV2> {
    override val prot: ClientProt = GameClientProt.EXAMINE_LOC_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ExamineLocV2 {
        val id = buffer.g3Alt2()
        return ExamineLocV2(id)
    }
}

package net.rsprox.protocol.v227.game.incoming.decoder.codec.npcs

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.npcs.ExamineNpc
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v227.game.incoming.decoder.prot.GameClientProt

internal class ExamineNpcDecoder : ProxyMessageDecoder<ExamineNpc> {
    override val prot: ClientProt = GameClientProt.EXAMINE_NPC

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ExamineNpc {
        val id = buffer.g2Alt3()
        return ExamineNpc(id)
    }
}

package net.rsprox.protocol.v226.game.incoming.decoder.codec.objs
import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.incoming.model.objs.ExamineObjV2
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v226.game.incoming.decoder.prot.GameClientProt

internal class ExamineObjV2Decoder : ProxyMessageDecoder<ExamineObjV2> {
    override val prot: ClientProt = GameClientProt.EXAMINE_OBJ_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ExamineObjV2 {
        val id = buffer.g2Alt1()
        val z = buffer.g2Alt2()
        val x = buffer.g2Alt1()
        return ExamineObjV2(
            id,
            x,
            z,
        )
    }
}

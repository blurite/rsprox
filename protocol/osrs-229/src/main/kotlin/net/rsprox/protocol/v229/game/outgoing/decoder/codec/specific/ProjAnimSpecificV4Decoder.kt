package net.rsprox.protocol.v229.game.outgoing.decoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.specific.ProjAnimSpecificV4
import net.rsprox.protocol.game.outgoing.model.zone.payload.util.CoordInBuildArea
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v229.game.outgoing.decoder.prot.GameServerProt

internal class ProjAnimSpecificV4Decoder : ProxyMessageDecoder<ProjAnimSpecificV4> {
    override val prot: ClientProt = GameServerProt.PROJANIM_SPECIFIC_V4

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ProjAnimSpecificV4 {
        val startHeight = buffer.g1Alt2()
        val coordInBuildArea = CoordInBuildArea(buffer.g3Alt2())
        val targetIndex = buffer.g3sAlt3()
        val endTime = buffer.g2Alt3()
        val deltaZ = buffer.g1s()
        val endHeight = buffer.g1Alt2()
        val id = buffer.g2Alt2()
        val sourceIndex = buffer.g3sAlt3()
        val progress = buffer.g2Alt1()
        val startTime = buffer.g2Alt2()
        val deltaX = buffer.g1sAlt2()
        val angle = buffer.g1()
        return ProjAnimSpecificV4(
            id,
            startHeight,
            endHeight,
            startTime,
            endTime,
            angle,
            progress,
            sourceIndex,
            targetIndex,
            coordInBuildArea,
            deltaX,
            deltaZ,
        )
    }
}

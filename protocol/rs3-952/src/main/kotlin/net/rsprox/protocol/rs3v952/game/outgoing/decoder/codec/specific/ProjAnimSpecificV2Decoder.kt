package net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.unsignedByteOrMinusOne
import net.rsprox.protocol.rs3.game.outgoing.model.specific.ProjAnimSpecificV2
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.ProjectileOffset
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class ProjAnimSpecificV2Decoder : ProxyMessageDecoder<ProjAnimSpecificV2> {
    override val prot: ClientProt = GameServerProt.PROJANIM_SPECIFIC_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ProjAnimSpecificV2 {
        val flags = buffer.g1()
        val target = buffer.g3Alt2()
        val endHeight = buffer.g2sAlt2()
        val source = buffer.g3Alt1()
        val deltaZ = buffer.g1Alt1().toByte().toInt()
        val progress = buffer.g2()
        val startZ = buffer.g2()
        val id = buffer.g2Alt1()
        val startHeight = buffer.g2sAlt3()
        val angle = buffer.g1Alt3().unsignedByteOrMinusOne()
        val startX = buffer.g2Alt3()
        val startTime = buffer.g2Alt3()
        val endTime = buffer.g2Alt1()
        val startOffset = buffer.g3Alt2()
        val endOffset = buffer.g3Alt3()
        val level = buffer.g1Alt1()
        val deltaX = buffer.g1Alt3().toByte().toInt()
        return ProjAnimSpecificV2(
            endTime = endTime,
            deltaZ = deltaZ,
            startX = startX,
            endOffset = ProjectileOffset(endOffset),
            angle = angle,
            startHeight = startHeight,
            flags = flags,
            target = target,
            startZ = startZ,
            deltaX = deltaX,
            id = id,
            source = source,
            level = level,
            startTime = startTime,
            endHeight = endHeight,
            progress = progress,
            startOffset = ProjectileOffset(startOffset),
        )
    }
}

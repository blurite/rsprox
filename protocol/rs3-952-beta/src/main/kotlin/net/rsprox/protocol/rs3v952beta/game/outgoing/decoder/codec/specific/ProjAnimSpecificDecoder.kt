package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.g1OrMinusOne
import net.rsprox.protocol.rs3.game.outgoing.model.specific.ProjAnimSpecific
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class ProjAnimSpecificDecoder : ProxyMessageDecoder<ProjAnimSpecific> {
    override val prot: ClientProt = GameServerProt.PROJANIM_SPECIFIC

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ProjAnimSpecific {
        val source = buffer.g3Alt3()
        val deltaX = buffer.g1Alt3().toByte().toInt()
        val progress = buffer.g2Alt1()
        val startZ = buffer.g2Alt1()
        val endTime = buffer.g2Alt1()
        val id = buffer.g2()
        val endHeight = buffer.g1Alt3().toByte().toInt()
        val angle = buffer.g1OrMinusOne()
        val startTime = buffer.g2Alt3()
        val flags = buffer.g1()
        val startX = buffer.g2Alt3()
        val deltaZ = buffer.g1Alt2().toByte().toInt()
        val level = buffer.g1Alt1()
        val target = buffer.g3Alt3()
        val startHeight = buffer.g1Alt1().toByte().toInt()
        return ProjAnimSpecific(
            progress = progress,
            startHeight = startHeight,
            startZ = startZ,
            level = level,
            source = source,
            angle = angle,
            flags = flags,
            startX = startX,
            deltaZ = deltaZ,
            endHeight = endHeight,
            target = target,
            deltaX = deltaX,
            endTime = endTime,
            startTime = startTime,
            id = id,
        )
    }
}

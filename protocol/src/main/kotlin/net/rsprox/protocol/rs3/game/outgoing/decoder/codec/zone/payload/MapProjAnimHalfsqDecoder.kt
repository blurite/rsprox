package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.g1OrMinusOne
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.MapProjAnimHalfsq
import net.rsprox.protocol.session.Session

@Consistent
public class MapProjAnimHalfsqDecoder(
    override val prot: ClientProt,
) : ProxyMessageDecoder<MapProjAnimHalfsq> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): MapProjAnimHalfsq {
        val packedCoordinate = buffer.g1()
        val flags = buffer.g1()
        val deltaX = buffer.g1s()
        val deltaZ = buffer.g1s()
        val source = buffer.g3()
        val target = buffer.g3()
        val id = buffer.g2()
        val startHeight = buffer.g1()
        val endHeight = buffer.g1()
        val startTime = buffer.g2()
        val endTime = buffer.g2()
        val angle = buffer.g1OrMinusOne()
        val progress = buffer.g2()
        return MapProjAnimHalfsq(
            coordinate = packedCoordinate,
            flags = flags,
            deltaX = deltaX,
            deltaZ = deltaZ,
            source = source,
            target = target,
            id = id,
            startHeight = startHeight,
            endHeight = endHeight,
            startTime = startTime,
            endTime = endTime,
            angle = angle,
            progress = progress,
        )
    }
}

package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.g1OrMinusOne
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.MapProjAnim
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class MapProjAnimDecoder : ProxyMessageDecoder<MapProjAnim> {
    override val prot: ClientProt = GameServerProt.MAP_PROJANIM

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): MapProjAnim {
        val packedCoordinate = buffer.g1()
        val deltaX = buffer.g1s()
        val deltaZ = buffer.g1s()
        val target = buffer.g3()
        val id = buffer.g2()
        val startHeight = buffer.g1s()
        val endHeight = buffer.g1s()
        val startTime = buffer.g2()
        val endTime = buffer.g2()
        val angle = buffer.g1OrMinusOne()
        val progress = buffer.g2()
        val unused0 = buffer.g1()
        val unused1 = buffer.g1()
        val unused2 = buffer.g1()
        return MapProjAnim(
            coordinate = packedCoordinate,
            deltaX = deltaX,
            deltaZ = deltaZ,
            target = target,
            id = id,
            startHeight = startHeight,
            endHeight = endHeight,
            startTime = startTime,
            endTime = endTime,
            angle = angle,
            progress = progress,
            unused0 = unused0,
            unused1 = unused1,
            unused2 = unused2,
        )
    }
}

package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.MapAnimV2
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class MapAnimV2Decoder : ProxyMessageDecoder<MapAnimV2> {
    override val prot: ClientProt = GameServerProt.MAP_ANIM_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): MapAnimV2 {
        val packedCoord = buffer.g1()
        val id = buffer.g2()
        val height = buffer.g2s()
        val packedDelay = buffer.g2()
        val rotation = buffer.g1()
        val unused0 = buffer.g1()
        val unused1 = buffer.g1()
        val unused2 = buffer.g1()
        val packedOffsets = buffer.g3()
        val xInZone = (packedCoord ushr 4) and 0x7
        val zInZone = packedCoord and 0x7
        return MapAnimV2(
            xInZone = xInZone,
            zInZone = zInZone,
            id = id,
            height = height,
            packedDelay = packedDelay,
            rotation = rotation,
            packedOffsets = packedOffsets,
            unused0 = unused0,
            unused1 = unused1,
            unused2 = unused2,
        )
    }
}

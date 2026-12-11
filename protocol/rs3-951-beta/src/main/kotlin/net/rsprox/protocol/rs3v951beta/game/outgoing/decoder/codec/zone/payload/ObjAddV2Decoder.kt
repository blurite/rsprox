package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.ObjAdd
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameZoneProt
import net.rsprox.protocol.session.Session

internal class ObjAddV2Decoder(
    override val prot: ClientProt = GameZoneProt.OBJ_ADD_V2,
) : ProxyMessageDecoder<ObjAdd> {
    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ObjAdd {
        val objId = buffer.g3Alt3()
        val packedCoord = buffer.g1Alt1()
        val count = buffer.g2Alt2()
        val xInZone = (packedCoord ushr 4) and 0x7
        val zInZone = packedCoord and 0x7
        val standaloneReserved = if (prot == GameServerProt.OBJ_ADD_V2) buffer.g1() else null
        return ObjAdd(
            true,
            objId,
            count,
            xInZone,
            zInZone,
            coordinateFlags = packedCoord ushr 7,
            standaloneReserved = standaloneReserved,
        )
    }
}

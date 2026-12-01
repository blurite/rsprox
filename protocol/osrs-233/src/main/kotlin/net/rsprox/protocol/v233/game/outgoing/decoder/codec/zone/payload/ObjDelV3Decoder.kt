package net.rsprox.protocol.v233.game.outgoing.decoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjDelV3
import net.rsprox.protocol.game.outgoing.model.zone.payload.util.CoordInZone
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v233.game.outgoing.decoder.prot.GameServerProt

internal class ObjDelV3Decoder : ProxyMessageDecoder<ObjDelV3> {
    override val prot: ClientProt = GameServerProt.OBJ_DEL_V3

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ObjDelV3 {
        val id = buffer.g2Alt1()
        val quantity = buffer.g4Alt3()
        val coordInZone = CoordInZone(buffer.g1Alt3())
        return ObjDelV3(
            id,
            quantity,
            coordInZone,
        )
    }
}

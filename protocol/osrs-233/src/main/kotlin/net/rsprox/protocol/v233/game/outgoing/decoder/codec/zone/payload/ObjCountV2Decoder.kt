package net.rsprox.protocol.v233.game.outgoing.decoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjCountV2
import net.rsprox.protocol.game.outgoing.model.zone.payload.util.CoordInZone
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v233.game.outgoing.decoder.prot.GameServerProt

internal class ObjCountV2Decoder : ProxyMessageDecoder<ObjCountV2> {
    override val prot: ClientProt = GameServerProt.OBJ_COUNT_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ObjCountV2 {
        val newQuantity = buffer.g4Alt2()
        val coordInZone = CoordInZone(buffer.g1Alt3())
        val id = buffer.g2Alt1()
        val oldQuantity = buffer.g4Alt3()
        return ObjCountV2(
            id,
            oldQuantity,
            newQuantity,
            coordInZone,
        )
    }
}

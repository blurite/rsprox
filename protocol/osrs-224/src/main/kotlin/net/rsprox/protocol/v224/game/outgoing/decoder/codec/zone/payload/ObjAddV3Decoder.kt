package net.rsprox.protocol.v224.game.outgoing.decoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.util.OpFlags
import net.rsprox.protocol.game.outgoing.model.zone.payload.ObjAddV3
import net.rsprox.protocol.game.outgoing.model.zone.payload.util.CoordInZone
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v224.game.outgoing.decoder.prot.GameServerProt

internal class ObjAddV3Decoder : ProxyMessageDecoder<ObjAddV3> {
    override val prot: ClientProt = GameServerProt.OBJ_ADD_V3

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): ObjAddV3 {
        val id = buffer.g2Alt3()
        val neverBecomesPublic = buffer.g1Alt2() == 1
        val quantity = buffer.g4Alt1()
        val opFlags = OpFlags(buffer.g1Alt3())
        val timeUntilPublic = buffer.g2Alt1()
        val timeUntilDespawn = buffer.g2Alt2()
        val coordInZone = CoordInZone(buffer.g1Alt3())
        val ownershipType = buffer.g1Alt3()
        return ObjAddV3(
            id,
            quantity,
            coordInZone,
            opFlags,
            timeUntilPublic,
            timeUntilDespawn,
            ownershipType,
            neverBecomesPublic,
        )
    }
}

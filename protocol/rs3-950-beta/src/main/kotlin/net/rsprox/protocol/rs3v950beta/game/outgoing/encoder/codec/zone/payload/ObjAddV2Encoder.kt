package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.ObjAdd
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class ObjAddV2Encoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ObjAdd> {
    override fun encode(
        buffer: JagByteBuf,
        message: ObjAdd,
    ) {
        buffer.p2Alt1(message.count)
        buffer.p1Alt2(((message.coordinateFlags ?: 0) shl 7) or (message.xInZone shl 4) or message.zInZone)
        buffer.p3Alt3(message.objId)
        if (prot == GameServerProt.OBJ_ADD_V2) {
            buffer.p1(message.standaloneReserved ?: 0)
        }
    }
}

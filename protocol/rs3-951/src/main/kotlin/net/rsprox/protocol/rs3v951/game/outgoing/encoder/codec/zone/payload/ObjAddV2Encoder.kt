package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.ObjAdd

internal class ObjAddV2Encoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ObjAdd> {
    override fun encode(
        buffer: JagByteBuf,
        message: ObjAdd,
    ) {
        buffer.p2Alt2(message.count)
        buffer.p1Alt3(((message.coordinateFlags ?: 0) shl 7) or (message.xInZone shl 4) or message.zInZone)
        buffer.p3Alt1(message.objId)
    }
}

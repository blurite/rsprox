package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.ObjCount

internal class ObjCountV3Encoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ObjCount> {
    override fun encode(
        buffer: JagByteBuf,
        message: ObjCount,
    ) {
        buffer.p1(((message.coordinateFlags ?: 0) shl 7) or (message.xInZone shl 4) or message.zInZone)
        buffer.p3(message.objId)
        buffer.pSmart2or4(message.oldQuantity)
        buffer.pSmart2or4(message.newQuantity)
    }
}

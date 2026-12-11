package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.ObjCount

internal class ObjCountEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ObjCount> {
    override fun encode(
        buffer: JagByteBuf,
        message: ObjCount,
    ) {
        buffer.p1((message.xInZone shl 4) or message.zInZone)
        buffer.p3(message.objId)
        buffer.p2(message.oldQuantity)
        buffer.p2(message.newQuantity)
    }
}

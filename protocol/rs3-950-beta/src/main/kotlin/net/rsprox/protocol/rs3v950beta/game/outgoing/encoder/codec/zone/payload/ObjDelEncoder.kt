package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.ObjDel

internal class ObjDelEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ObjDel> {
    override fun encode(
        buffer: JagByteBuf,
        message: ObjDel,
    ) {
        buffer.p1Alt1(((message.coordinateFlags ?: 0) shl 7) or (message.xInZone shl 4) or message.zInZone)
        buffer.p3Alt3(message.objId)
    }
}

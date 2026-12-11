package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.ObjAdd

internal class ObjAddEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ObjAdd> {
    override fun encode(
        buffer: JagByteBuf,
        message: ObjAdd,
    ) {
        buffer.p3Alt1(message.objId)
        buffer.p1Alt3((message.xInZone shl 4) or message.zInZone)
        buffer.p2(message.count)
    }
}

package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.ObjReveal

internal class ObjRevealEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, ObjReveal> {
    override fun encode(
        buffer: JagByteBuf,
        message: ObjReveal,
    ) {
        buffer.p2Alt1(message.count)
        buffer.p2Alt2(message.excludedPlayerIndex)
        buffer.p3Alt1(message.objId)
        buffer.p1Alt3((message.xInZone shl 4) or message.zInZone)
    }
}

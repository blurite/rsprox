package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.zone.payload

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
        buffer.p2(message.count)
        buffer.p2Alt3(message.excludedPlayerIndex)
        buffer.p1Alt3((message.xInZone shl 4) or message.zInZone)
        buffer.p3(message.objId)
    }
}

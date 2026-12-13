package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.writeLocationTransform
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.LocAddChange

internal class LocAddChangeEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, LocAddChange> {
    override fun encode(
        buffer: JagByteBuf,
        message: LocAddChange,
    ) {
        val extended = if (message.hasExtendedTransform) 0x80 else 0
        buffer.p1Alt3((message.shape shl 2) or message.rotation or extended)
        buffer.p1Alt1((message.xInZone shl 4) or message.zInZone or message.reservedCoordinateBits)
        buffer.p4Alt2(message.locId)
        if (message.hasExtendedTransform) {
            buffer.writeLocationTransform(
                message.rotationX,
                message.rotationY,
                message.rotationZ,
                message.rotationW,
                message.translationX,
                message.translationY,
                message.translationZ,
                message.scaleX,
                message.scaleY,
                message.scaleZ,
            )
        }
    }
}

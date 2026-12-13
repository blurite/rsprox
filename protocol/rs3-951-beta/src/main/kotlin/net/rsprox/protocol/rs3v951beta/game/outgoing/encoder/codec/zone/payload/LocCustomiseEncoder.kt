package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.writeLocationCustomisation
import net.rsprox.protocol.rs3.game.outgoing.encoder.codec.zone.writeLocationTransform
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.LocCustomise

internal class LocCustomiseEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, LocCustomise> {
    override fun encode(
        buffer: JagByteBuf,
        message: LocCustomise,
    ) {
        val extended = if (message.hasExtendedTransform) 0x80 else 0
        val flags = requireNotNull(message.customisationFlags)
        buffer.p1Alt3((message.xInZone shl 4) or message.zInZone or message.reservedCoordinateBits)
        buffer.p4(message.locId)
        buffer.p1Alt1(flags)
        buffer.p1Alt2((message.shape shl 2) or message.rotation or extended)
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
        buffer.writeLocationCustomisation(message, flags)
    }
}

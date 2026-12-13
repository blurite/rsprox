package net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.zone.readLocTransform
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.LOC_RESERVED_COORDINATE_MASK
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.LocDel
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class LocDelDecoder : ProxyMessageDecoder<LocDel> {
    override val prot: ClientProt = GameServerProt.LOC_DEL

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): LocDel {
        val shapeRotationByte = buffer.g1Alt2()
        val packedCoord = buffer.g1Alt2()
        val xInZone = (packedCoord ushr 4) and 0x7
        val zInZone = packedCoord and 0x7
        val shape = (shapeRotationByte ushr 2) and 0x1F
        val rotation = shapeRotationByte and 0x3
        // The shared native shape reader also accepts an extension in enclosed updates.
        // Standalone framing stays two bytes; an incomplete extension must fail normally.
        val hasExtendedTransform = shapeRotationByte and 0x80 != 0
        val transform = buffer.readLocTransform(hasExtendedTransform)

        return LocDel(
            xInZone,
            zInZone,
            shape,
            rotation,
            hasExtendedTransform,
            transform.rotationX,
            transform.rotationY,
            transform.rotationZ,
            transform.rotationW,
            transform.translationX,
            transform.translationY,
            transform.translationZ,
            transform.scaleX,
            transform.scaleY,
            transform.scaleZ,
            reservedCoordinateBits = packedCoord and LOC_RESERVED_COORDINATE_MASK,
        )
    }
}

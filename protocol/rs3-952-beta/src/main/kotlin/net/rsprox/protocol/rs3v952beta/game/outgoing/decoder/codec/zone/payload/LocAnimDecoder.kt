package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.zone.readLocTransform
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.LOC_RESERVED_COORDINATE_MASK
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.LocAnim
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class LocAnimDecoder : ProxyMessageDecoder<LocAnim> {
    override val prot: ClientProt = GameServerProt.LOC_ANIM

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): LocAnim {
        val id = buffer.g4Alt3()
        val packedCoord = buffer.g1Alt2()
        val shapeRot = buffer.g1Alt2()
        val delay = buffer.g1Alt1()
        val shape = (shapeRot ushr 2) and 0x1F
        val rotation = shapeRot and 0x3
        val zInZone = packedCoord and 0x7
        val xInZone = (packedCoord ushr 4) and 0x7

        // Extensions follow all seven base bytes, not the shape byte itself.
        val hasExtendedTransform = shapeRot and 0x80 != 0
        val transform = buffer.readLocTransform(hasExtendedTransform)

        return LocAnim(
            id,
            xInZone,
            zInZone,
            shape,
            rotation,
            delay,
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

package net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.zone.readLocTransform
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.LOC_RESERVED_COORDINATE_MASK
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.LocAddChange
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class LocAddChangeDecoder : ProxyMessageDecoder<LocAddChange> {
    override val prot: ClientProt = GameServerProt.LOC_ADD_CHANGE

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): LocAddChange {
        val packedCoord = buffer.g1Alt2()
        val zInZone = packedCoord and 0x7
        val xInZone = (packedCoord ushr 4) and 0x7

        val locId = buffer.g4Alt3()

        val shapeRotationByte = buffer.g1Alt2()
        val shape = (shapeRotationByte ushr 2) and 0x1F
        val rotation = shapeRotationByte and 0x3
        val hasExtendedTransform = (shapeRotationByte and 0x80) != 0

        val transform = buffer.readLocTransform(hasExtendedTransform)

        return LocAddChange(
            locId,
            shape,
            rotation,
            xInZone,
            zInZone,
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

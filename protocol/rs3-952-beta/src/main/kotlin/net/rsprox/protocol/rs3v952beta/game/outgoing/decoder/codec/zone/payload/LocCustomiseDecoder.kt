package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.zone.payload

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.decoder.codec.zone.readLocTransform
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.LOC_RESERVED_COORDINATE_MASK
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.LocCustomise
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class LocCustomiseDecoder : ProxyMessageDecoder<LocCustomise> {
    override val prot: ClientProt = GameServerProt.LOC_CUSTOMISE

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): LocCustomise {
        val coordByte = buffer.g1Alt3()
        val locId = buffer.g4Alt2()
        val flagsByte = buffer.g1Alt1()
        val shapeRotationByte = buffer.g1()
        val zInZone = coordByte and 0x7
        val xInZone = (coordByte ushr 4) and 0x7
        val shape = (shapeRotationByte ushr 2) and 0x1F
        val rotation = shapeRotationByte and 0x3

        val hasExtendedTransform = (shapeRotationByte and 0x80) != 0
        val transform = buffer.readLocTransform(hasExtendedTransform)

        var models: IntArray? = null
        var recolours: IntArray? = null
        var retextures: IntArray? = null

        if ((flagsByte and RESET_CUSTOMISATION_FLAG) == 0) {
            if ((flagsByte and REPLACE_MODELS_FLAG) != 0) {
                val count = buffer.g1()
                models = IntArray(count) { buffer.g4() }
            }
            if ((flagsByte and RECOLOUR_FLAG) != 0) {
                val count = buffer.g1()
                recolours = IntArray(count) { buffer.g2() }
            }
            if ((flagsByte and RETEXTURE_FLAG) != 0) {
                val count = buffer.g1()
                retextures = IntArray(count) { buffer.g2() }
            }
        }

        return LocCustomise(
            locId,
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
            models,
            recolours,
            retextures,
            flagsByte,
            reservedCoordinateBits = coordByte and LOC_RESERVED_COORDINATE_MASK,
        )
    }

    private companion object {
        const val RESET_CUSTOMISATION_FLAG = 0x1
        const val REPLACE_MODELS_FLAG = 0x2
        const val RECOLOUR_FLAG = 0x4
        const val RETEXTURE_FLAG = 0x8
    }
}

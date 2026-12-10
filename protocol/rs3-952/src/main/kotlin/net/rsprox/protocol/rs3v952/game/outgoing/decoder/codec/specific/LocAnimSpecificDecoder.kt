package net.rsprox.protocol.rs3v952.game.outgoing.decoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.specific.LocAnimSpecific
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class LocAnimSpecificDecoder : ProxyMessageDecoder<LocAnimSpecific> {
    override val prot: ClientProt = GameServerProt.LOC_ANIM_SPECIFIC

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): LocAnimSpecific {
        val delay = buffer.g1Alt2()
        val shapeRotation = buffer.g1Alt1()
        // This fixed-size packet only carries the base location-shape encoding.
        require(
            shapeRotation and EXTENDED_SHAPE_FLAG == 0,
        ) { "Extended location shape in fixed-size LOC_ANIM_SPECIFIC" }
        val animation = buffer.g4()
        val coordinate = buffer.g4Alt3()
        return LocAnimSpecific(
            shapeRotation,
            delay,
            animation,
            coordinate,
        )
    }

    private companion object {
        const val EXTENDED_SHAPE_FLAG = 0x80
    }
}

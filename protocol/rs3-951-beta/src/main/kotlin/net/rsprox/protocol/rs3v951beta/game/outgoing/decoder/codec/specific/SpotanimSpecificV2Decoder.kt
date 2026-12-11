package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.g2OrMinusOne
import net.rsprox.protocol.rs3.game.outgoing.model.specific.SpotanimSpecificV2
import net.rsprox.protocol.rs3.game.outgoing.model.zone.payload.ProjectileOffset
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class SpotanimSpecificV2Decoder : ProxyMessageDecoder<SpotanimSpecificV2> {
    override val prot: ClientProt = GameServerProt.SPOTANIM_SPECIFIC_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): SpotanimSpecificV2 {
        val target = buffer.g4Alt3()
        val rotationFlags = buffer.g1Alt2()
        val height = buffer.g2sAlt2()
        val id = buffer.g2OrMinusOne()
        val packedDelay = buffer.g2Alt2()
        val offset = ProjectileOffset(buffer.g3())
        val slot = buffer.g1()
        return SpotanimSpecificV2(
            target,
            rotationFlags,
            offset,
            slot,
            height,
            id,
            packedDelay,
        )
    }
}

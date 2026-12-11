package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt2
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.g2OrMinusOne
import net.rsprox.protocol.common.unsignedShortOrMinusOne
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetTargetParam
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfSetTargetParamDecoder : ProxyMessageDecoder<IfSetTargetParam> {
    override val prot: ClientProt = GameServerProt.IF_SETTARGETPARAM

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfSetTargetParam {
        val fromSlot = buffer.g2OrMinusOne()
        val toSlot = buffer.g2Alt2().unsignedShortOrMinusOne()
        val targetParam = buffer.g2Alt2()
        val combinedId = buffer.gCombinedIdAlt2()
        return IfSetTargetParam(
            combinedId,
            targetParam,
            fromSlot,
            toSlot,
        )
    }
}

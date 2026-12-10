package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedId
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetTargetParam
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfSetTargetParamDecoder : ProxyMessageDecoder<IfSetTargetParam> {
    override val prot: ClientProt = GameServerProt.IF_SETTARGETPARAM

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfSetTargetParam {
        val combinedId = buffer.gCombinedId()
        val fromSlot = buffer.g2().let { if (it == 65535) -1 else it }
        val targetParam = buffer.g2Alt3()
        val toSlot = buffer.g2Alt3().let { if (it == 65535) -1 else it }
        return IfSetTargetParam(
            combinedId,
            targetParam,
            fromSlot,
            toSlot,
        )
    }
}

package net.rsprox.protocol.rs3v951.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedId
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.unsignedMediumOrMinusOne
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetObject
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfSetObjectDecoder : ProxyMessageDecoder<IfSetObject> {
    override val prot: ClientProt = GameServerProt.IF_SETOBJECT_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfSetObject {
        val count = buffer.g4Alt3()
        val combinedId = buffer.gCombinedId()
        val objId = buffer.g3Alt2().unsignedMediumOrMinusOne()
        return IfSetObject(
            combinedId,
            objId,
            count,
        )
    }
}

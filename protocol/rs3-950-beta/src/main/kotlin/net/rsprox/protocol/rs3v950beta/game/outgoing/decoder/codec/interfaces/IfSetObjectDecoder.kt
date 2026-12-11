package net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt1
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.unsignedMediumOrMinusOne
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetObject
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfSetObjectDecoder : ProxyMessageDecoder<IfSetObject> {
    override val prot: ClientProt = GameServerProt.IF_SETOBJECT_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfSetObject {
        val combinedId = buffer.gCombinedIdAlt1()
        val objId = buffer.g3Alt3().unsignedMediumOrMinusOne()
        val count = buffer.g4Alt3()
        return IfSetObject(
            combinedId,
            objId,
            count,
        )
    }
}

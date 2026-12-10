package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt3
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.g8Alt1
import net.rsprox.protocol.common.unsignedMediumOrMinusOne
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfSetObjectLongV2
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfSetObjectLongV2Decoder : ProxyMessageDecoder<IfSetObjectLongV2> {
    override val prot: ClientProt = GameServerProt.IF_SETOBJECT_LONG_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfSetObjectLongV2 {
        val quantity = buffer.g8Alt1()
        val combinedId = buffer.gCombinedIdAlt3()
        val objId = buffer.g3Alt1().unsignedMediumOrMinusOne()
        return IfSetObjectLongV2(
            quantity,
            combinedId,
            objId,
        )
    }
}

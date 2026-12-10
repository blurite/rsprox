package net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.codec.selection

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.unsignedShortOrMinusOne
import net.rsprox.protocol.rs3.game.outgoing.model.selection.SetLocOpOverride
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class SetLocOpOverrideDecoder : ProxyMessageDecoder<SetLocOpOverride> {
    override val prot: ClientProt = GameServerProt.SET_LOC_OP_OVERRIDE

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): SetLocOpOverride {
        val cursor = buffer.g2Alt3().unsignedShortOrMinusOne()
        val overrideEnd = buffer.g4Alt2()
        val operation = buffer.g1Alt2()
        val overrideStart = buffer.g4Alt2()
        val label = buffer.gjstr()
        return SetLocOpOverride(overrideStart, operation, label, cursor, overrideEnd)
    }
}

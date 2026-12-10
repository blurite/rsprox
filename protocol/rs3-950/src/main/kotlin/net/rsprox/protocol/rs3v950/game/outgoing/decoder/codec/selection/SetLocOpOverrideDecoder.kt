package net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.selection

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.common.g2OrMinusOne
import net.rsprox.protocol.rs3.game.outgoing.model.selection.SetLocOpOverride
import net.rsprox.protocol.rs3v950.buffer.readNativeString
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class SetLocOpOverrideDecoder : ProxyMessageDecoder<SetLocOpOverride> {
    override val prot: ClientProt = GameServerProt.SET_LOC_OP_OVERRIDE

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): SetLocOpOverride {
        val paramId = buffer.g4Alt2()
        val opIndex = buffer.g1Alt2()
        val op = buffer.readNativeString()
        val cursor = buffer.g2OrMinusOne()
        val paramValue = buffer.g4Alt3()
        return SetLocOpOverride(paramId, opIndex, op, cursor, paramValue)
    }
}

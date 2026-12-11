package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.selection

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.selection.LocSelectConfigure
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class LocSelectConfigureDecoder : ProxyMessageDecoder<LocSelectConfigure> {
    override val prot: ClientProt = GameServerProt.LOCSELECT_CONFIGURE

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): LocSelectConfigure {
        val flags = buffer.g1Alt1()
        val minimumCoordinate = buffer.g4Alt1()
        val enabled = buffer.g1Alt2() == 1
        val maximumCoordinate = buffer.g4Alt3()
        val id = buffer.g4Alt2()
        return LocSelectConfigure(
            id,
            enabled,
            minimumCoordinate,
            flags,
            maximumCoordinate,
        )
    }
}

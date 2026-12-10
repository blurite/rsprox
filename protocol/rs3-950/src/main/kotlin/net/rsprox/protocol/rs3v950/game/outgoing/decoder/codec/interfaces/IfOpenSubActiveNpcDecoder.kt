package net.rsprox.protocol.rs3v950.game.outgoing.decoder.codec.interfaces

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.util.gCombinedIdAlt3
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.interfaces.IfOpenSubActiveNpc
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

internal class IfOpenSubActiveNpcDecoder : ProxyMessageDecoder<IfOpenSubActiveNpc> {
    override val prot: ClientProt = GameServerProt.IF_OPENSUB_ACTIVE_NPC

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): IfOpenSubActiveNpc {
        val xtea0 = buffer.g4Alt2()
        val npcIndex = buffer.g2Alt2()
        val interfaceId = buffer.g2Alt1()
        val xtea1 = buffer.g4()
        val destinationCombinedId = buffer.gCombinedIdAlt3()
        val xtea2 = buffer.g4Alt2()
        val xtea3 = buffer.g4()
        val layer = buffer.g1Alt2()
        return IfOpenSubActiveNpc(
            xtea0 = xtea0,
            npcIndex = npcIndex,
            interfaceId = interfaceId,
            xtea1 = xtea1,
            destinationCombinedId = destinationCombinedId,
            xtea2 = xtea2,
            xtea3 = xtea3,
            layer = layer,
        )
    }
}

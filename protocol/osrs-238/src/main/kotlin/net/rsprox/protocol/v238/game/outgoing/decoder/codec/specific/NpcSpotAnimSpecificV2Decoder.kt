package net.rsprox.protocol.v238.game.outgoing.decoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.game.outgoing.model.specific.NpcSpotAnimSpecificV2
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.v238.game.outgoing.decoder.prot.GameServerProt

internal class NpcSpotAnimSpecificV2Decoder : ProxyMessageDecoder<NpcSpotAnimSpecificV2> {
    override val prot: ClientProt = GameServerProt.NPC_SPOTANIM_SPECIFIC_V2

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): NpcSpotAnimSpecificV2 {
        val packed = buffer.g4Alt3()
        val slot = buffer.g1Alt1()
        val id = buffer.g2Alt2()
        val index = buffer.g2Alt2()
        val height = packed ushr 16
        val delay = packed and 0xFFFF
        return NpcSpotAnimSpecificV2(
            index,
            id,
            slot,
            height,
            delay,
        )
    }
}

package net.rsprox.protocol.v236.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.NpcSpotAnimSpecificV2
import net.rsprox.protocol.v236.game.outgoing.decoder.prot.GameServerProt

internal class NpcSpotAnimSpecificV2Encoder : MessageEncoder<GameServerProt, NpcSpotAnimSpecificV2> {
    override val prot: GameServerProt = GameServerProt.NPC_SPOTANIM_SPECIFIC_V2

    override fun encode(
        buffer: JagByteBuf,
        message: NpcSpotAnimSpecificV2,
    ) {
        buffer.p2Alt3(message.index)
        buffer.p4Alt3((message.height shl 16) or message.delay)
        buffer.p2Alt1(message.id)
        buffer.p1(message.slot)
    }
}

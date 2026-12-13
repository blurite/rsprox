package net.rsprox.protocol.v230.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.NpcHeadIconSpecific
import net.rsprox.protocol.v230.game.outgoing.decoder.prot.GameServerProt

internal class NpcHeadIconSpecificEncoder : MessageEncoder<GameServerProt, NpcHeadIconSpecific> {
    override val prot: GameServerProt = GameServerProt.NPC_HEADICON_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: NpcHeadIconSpecific,
    ) {
        buffer.p2(message.index)
        buffer.p2Alt3(message.spriteIndex)
        buffer.p4Alt3(message.spriteGroup)
        buffer.p1(message.headIconSlot)
    }
}

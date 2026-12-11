package net.rsprox.protocol.v241.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.NpcHeadIconSpecific
import net.rsprox.protocol.v241.game.outgoing.decoder.prot.GameServerProt

internal class NpcHeadIconSpecificEncoder : MessageEncoder<GameServerProt, NpcHeadIconSpecific> {
    override val prot: GameServerProt = GameServerProt.NPC_HEADICON_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: NpcHeadIconSpecific,
    ) {
        buffer.p2(message.index)
        buffer.p2Alt2(message.spriteIndex)
        buffer.p4Alt1(message.spriteGroup)
        buffer.p1Alt1(message.headIconSlot)
    }
}

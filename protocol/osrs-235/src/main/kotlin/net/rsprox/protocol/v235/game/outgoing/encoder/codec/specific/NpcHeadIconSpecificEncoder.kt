package net.rsprox.protocol.v235.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.NpcHeadIconSpecific
import net.rsprox.protocol.v235.game.outgoing.decoder.prot.GameServerProt

internal class NpcHeadIconSpecificEncoder : MessageEncoder<GameServerProt, NpcHeadIconSpecific> {
    override val prot: GameServerProt = GameServerProt.NPC_HEADICON_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: NpcHeadIconSpecific,
    ) {
        buffer.p4Alt2(message.spriteGroup)
        buffer.p2Alt3(message.spriteIndex)
        buffer.p2Alt2(message.index)
        buffer.p1Alt2(message.headIconSlot)
    }
}

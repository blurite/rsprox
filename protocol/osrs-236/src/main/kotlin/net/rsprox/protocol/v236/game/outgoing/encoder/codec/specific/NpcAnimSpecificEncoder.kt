package net.rsprox.protocol.v236.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.NpcAnimSpecific
import net.rsprox.protocol.v236.game.outgoing.decoder.prot.GameServerProt

internal class NpcAnimSpecificEncoder : MessageEncoder<GameServerProt, NpcAnimSpecific> {
    override val prot: GameServerProt = GameServerProt.NPC_ANIM_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: NpcAnimSpecific,
    ) {
        buffer.p2Alt3(message.id)
        buffer.p1Alt2(message.delay)
        buffer.p2Alt3(message.index)
    }
}

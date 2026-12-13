package net.rsprox.protocol.v234.game.outgoing.encoder.codec.specific

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.specific.NpcAnimSpecific
import net.rsprox.protocol.v234.game.outgoing.decoder.prot.GameServerProt

internal class NpcAnimSpecificEncoder : MessageEncoder<GameServerProt, NpcAnimSpecific> {
    override val prot: GameServerProt = GameServerProt.NPC_ANIM_SPECIFIC

    override fun encode(
        buffer: JagByteBuf,
        message: NpcAnimSpecific,
    ) {
        buffer.p2Alt2(message.index)
        buffer.p1Alt1(message.delay)
        buffer.p2(message.id)
    }
}

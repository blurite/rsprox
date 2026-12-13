package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetNpcAttackPriority
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class SetNpcAttackPriorityEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, SetNpcAttackPriority> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetNpcAttackPriority,
    ) {
        buffer.p1Alt2(message.priority)
    }
}

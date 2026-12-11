package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetPlayerAttackPriority
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class SetPlayerAttackPriorityEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, SetPlayerAttackPriority> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetPlayerAttackPriority,
    ) {
        buffer.p1Alt3(message.priority)
    }
}

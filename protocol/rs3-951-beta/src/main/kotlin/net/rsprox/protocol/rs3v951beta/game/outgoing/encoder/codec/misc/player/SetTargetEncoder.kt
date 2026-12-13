package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetTarget
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class SetTargetEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, SetTarget> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetTarget,
    ) {
        buffer.p3Alt2(message.target)
    }
}

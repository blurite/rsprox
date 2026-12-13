package net.rsprox.protocol.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.misc.player.MessageGame
import net.rsprox.protocol.toInt

@Consistent
public class MessageGameEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, MessageGame> {
    override fun encode(
        buffer: JagByteBuf,
        message: MessageGame,
    ) {
        buffer.pSmart1or2(message.type)
        buffer.p1((message.name != null).toInt())
        message.name?.let { buffer.pjstr(it) }
        buffer.pjstr(message.message)
    }
}

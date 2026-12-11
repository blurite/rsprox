package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetPlayerOp
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.toInt

internal class SetPlayerOpEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, SetPlayerOp> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetPlayerOp,
    ) {
        buffer.pjstr(message.text)
        buffer.p2Alt1(message.cursor)
        val defaultPriorityByte = (!message.priority).toInt()
        val priorityByte = message.priorityByte?.takeIf { (it == 0) == message.priority } ?: defaultPriorityByte
        buffer.p1(priorityByte)
        buffer.p1Alt3(message.slot + 1)
    }
}

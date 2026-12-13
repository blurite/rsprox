package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetPlayerOp
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class SetPlayerOpEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, SetPlayerOp> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetPlayerOp,
    ) {
        buffer.p2Alt3(message.cursor)
        val defaultPriorityByte = if (message.priority) 0x80 else 0
        val priorityByte = message.priorityByte?.takeIf { (it == 0x80) == message.priority } ?: defaultPriorityByte
        buffer.p1(priorityByte)
        buffer.p1Alt3(message.slot + 1)
        buffer.pjstr(message.text)
    }
}

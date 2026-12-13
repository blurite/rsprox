package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.SetPlayerOp
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class SetPlayerOpEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, SetPlayerOp> {
    override fun encode(
        buffer: JagByteBuf,
        message: SetPlayerOp,
    ) {
        val defaultPriorityByte = if (message.priority) 0x80 else 0
        val priorityByte = message.priorityByte?.takeIf { (it == 0x80) == message.priority } ?: defaultPriorityByte
        buffer.p1(priorityByte)
        buffer.pjstr(message.text)
        buffer.p1Alt2(message.slot + 1)
        buffer.p2Alt2(message.cursor)
    }
}

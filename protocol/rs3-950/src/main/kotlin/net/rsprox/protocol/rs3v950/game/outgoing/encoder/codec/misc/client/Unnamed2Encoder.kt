package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.Unnamed2
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class Unnamed2Encoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, Unnamed2> {
    override fun encode(
        buffer: JagByteBuf,
        message: Unnamed2,
    ) {
        require(message.records.size == message.count.coerceAtLeast(0)) { "Incorrect reserved record count" }
        buffer.p4(message.count)
        for ((first, second, third, fourth) in message.records) {
            buffer.p1(first)
            buffer.p1(second)
            buffer.p1(third)
            buffer.p1(fourth)
        }
        buffer.p4(requireNotNull(message.discardedFooter))
    }
}

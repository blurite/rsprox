package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.misc.client.Unnamed1
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class Unnamed1Encoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, Unnamed1> {
    override fun encode(
        buffer: JagByteBuf,
        message: Unnamed1,
    ) {
        buffer.p1(message.mode)
        when (message.mode) {
            1 -> buffer.p2(requireNotNull(message.modeWord))
            2 -> {
                val (first, second, third) = requireNotNull(message.modeBytes)
                buffer.p1(first)
                buffer.p1(second)
                buffer.p1(third)
            }
        }
        buffer.p1(message.textFlag)
        if (message.textFlag == 0) {
            buffer.pStringCp1252(requireNotNull(message.discardedText))
        }
    }
}

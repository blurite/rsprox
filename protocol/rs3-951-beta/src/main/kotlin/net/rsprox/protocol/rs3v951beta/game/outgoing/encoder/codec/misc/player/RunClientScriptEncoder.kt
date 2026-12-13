package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.RunClientScript
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class RunClientScriptEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, RunClientScript> {
    override fun encode(
        buffer: JagByteBuf,
        message: RunClientScript,
    ) {
        require(message.types.size == message.values.size) { "Incorrect client script argument count" }
        buffer.pStringCp1252(message.types.concatToString())
        for (index in message.types.indices.reversed()) {
            val value = message.values[index]
            when (message.types[index]) {
                's' -> buffer.pStringCp1252(value as String)
                'l' -> buffer.p8(value as Long)
                else -> buffer.p4(value as Int)
            }
        }
        buffer.p4(message.id)
    }
}

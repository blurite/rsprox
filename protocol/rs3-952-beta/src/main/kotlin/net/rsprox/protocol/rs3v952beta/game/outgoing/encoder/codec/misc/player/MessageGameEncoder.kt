package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.misc.player

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.MessageGame
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class MessageGameEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, MessageGame> {
    override fun encode(
        buffer: JagByteBuf,
        message: MessageGame,
    ) {
        buffer.pSmart1or2(message.type)
        buffer.p4(message.channel)
        buffer.p1(message.flags)
        if (message.flags and 1 == 1) {
            buffer.pStringCp1252(requireNotNull(message.sender))
        }
        if (message.flags and 3 == 3) {
            buffer.pStringCp1252(requireNotNull(message.baseName))
        }
        buffer.pStringCp1252(message.message)
    }
}

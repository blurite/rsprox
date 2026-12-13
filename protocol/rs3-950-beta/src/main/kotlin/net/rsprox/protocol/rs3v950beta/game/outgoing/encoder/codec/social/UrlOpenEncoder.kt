package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.social.UrlOpen
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class UrlOpenEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, UrlOpen> {
    override fun encode(
        buffer: JagByteBuf,
        message: UrlOpen,
    ) {
        buffer.p1(message.mode)
        buffer.pStringCp1252(message.url)
        if (message.mode == 1) {
            buffer.pStringCp1252(requireNotNull(message.preferredUrl))
        }
    }
}

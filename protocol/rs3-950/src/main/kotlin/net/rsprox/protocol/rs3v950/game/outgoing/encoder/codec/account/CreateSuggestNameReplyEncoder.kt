package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.account

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.outgoing.model.account.CreateSuggestNameReply
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class CreateSuggestNameReplyEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, CreateSuggestNameReply> {
    override fun encode(
        buffer: JagByteBuf,
        message: CreateSuggestNameReply,
    ) {
        buffer.pStringCp1252(message.name)
    }
}

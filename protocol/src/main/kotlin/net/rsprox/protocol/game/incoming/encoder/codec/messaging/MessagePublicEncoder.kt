package net.rsprox.protocol.game.incoming.encoder.codec.messaging

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.messaging.MessagePublic

@Consistent
public class MessagePublicEncoder<P : ClientProt>(
    override val prot: P,
    private val huffmanCodec: HuffmanCodec,
) : MessageEncoder<P, MessagePublic> {
    override fun encode(
        buffer: JagByteBuf,
        message: MessagePublic,
    ) {
        val pattern = message.pattern
        val patternSize = if (message.colour in 13..20) message.colour - 12 else 0
        require((pattern?.length ?: 0) == patternSize) { "Pattern length does not match public chat colour" }
        require(message.type == CLAN_MAIN_CHANNEL || message.clanType == -1) { "Clan type requires clan chat" }
        buffer.p1(message.type)
        buffer.p1(message.colour)
        buffer.p1(message.effect)
        if (pattern != null) buffer.pdata(pattern.asByteArray())
        huffmanCodec.encode(buffer, message.message)
        if (message.type == CLAN_MAIN_CHANNEL) buffer.p1(message.clanType)
    }
}

private const val CLAN_MAIN_CHANNEL = 3

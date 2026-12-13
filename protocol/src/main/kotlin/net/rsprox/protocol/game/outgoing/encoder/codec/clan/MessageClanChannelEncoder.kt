package net.rsprox.protocol.game.outgoing.encoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.clan.MessageClanChannel

@Consistent
public class MessageClanChannelEncoder<P : ServerProt>(
    override val prot: P,
    private val huffmanCodec: HuffmanCodec,
) : MessageEncoder<P, MessageClanChannel> {
    override fun encode(
        buffer: JagByteBuf,
        message: MessageClanChannel,
    ) {
        buffer.p1(message.clanType)
        buffer.pjstr(message.name)
        buffer.p2(message.worldId)
        buffer.p3(message.worldMessageCounter)
        buffer.p1(message.chatCrownType)
        huffmanCodec.encode(buffer, message.message)
    }
}

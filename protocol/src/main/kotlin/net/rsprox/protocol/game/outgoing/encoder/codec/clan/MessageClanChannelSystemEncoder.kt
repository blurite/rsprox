package net.rsprox.protocol.game.outgoing.encoder.codec.clan

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.outgoing.model.clan.MessageClanChannelSystem

@Consistent
public class MessageClanChannelSystemEncoder<P : ServerProt>(
    override val prot: P,
    private val huffmanCodec: HuffmanCodec,
) : MessageEncoder<P, MessageClanChannelSystem> {
    override fun encode(
        buffer: JagByteBuf,
        message: MessageClanChannelSystem,
    ) {
        buffer.p1(message.clanType)
        buffer.p2(message.worldId)
        buffer.p3(message.worldMessageCounter)
        huffmanCodec.encode(buffer, message.message)
    }
}

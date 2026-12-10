package net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.codec.social

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessageFriendchannel
import net.rsprox.protocol.rs3v950beta.buffer.readNativeHuffman
import net.rsprox.protocol.rs3v950beta.buffer.readNativeString
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class MessageFriendchannelDecoder(
    private val huffmanCodec: HuffmanCodec?,
) : ProxyMessageDecoder<MessageFriendchannel> {
    override val prot: ClientProt = GameServerProt.MESSAGE_FRIENDCHANNEL

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): MessageFriendchannel {
        val baseNameFlag = buffer.g1()
        val sender = buffer.readNativeString()
        val baseName = if (baseNameFlag == 1) buffer.readNativeString() else null
        val channelName = buffer.readNativeString()
        val messageWorld = buffer.g2()
        val messageCounter = buffer.g3()
        val chatCrown = buffer.g1()
        val message = buffer.readNativeHuffman(huffmanCodec)
        return MessageFriendchannel(
            baseNameFlag,
            sender,
            baseName,
            channelName,
            messageWorld,
            messageCounter,
            chatCrown,
            message,
        )
    }
}

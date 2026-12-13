package net.rsprox.protocol.v229.game.incoming.encoder.codec.misc.client

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.game.incoming.model.misc.client.SendPingReply
import net.rsprox.protocol.v229.game.incoming.decoder.prot.GameClientProt

internal class SendPingReplyEncoder : MessageEncoder<GameClientProt, SendPingReply> {
    override val prot: GameClientProt = GameClientProt.SEND_PING_REPLY

    override fun encode(
        buffer: JagByteBuf,
        message: SendPingReply,
    ) {
        buffer.p1Alt1(message.fps)
        buffer.p4Alt3(message.value1)
        buffer.p4Alt1(message.value2)
        buffer.p1Alt2(message.gcPercentTime)
    }
}

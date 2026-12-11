package net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.SendPingReply
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt

internal class SendPingReplyEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, SendPingReply> {
    override fun encode(
        buffer: JagByteBuf,
        message: SendPingReply,
    ) {
        buffer.p4(message.challengeB)
        buffer.p1(message.fps)
        buffer.p4(message.challengeA)
    }
}

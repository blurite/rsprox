package net.rsprox.protocol.rs3v952beta.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.SendPingReply
import net.rsprox.protocol.rs3v952beta.game.incoming.decoder.prot.GameClientProt

internal class SendPingReplyEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, SendPingReply> {
    override fun encode(
        buffer: JagByteBuf,
        message: SendPingReply,
    ) {
        buffer.p4(message.challengeA)
        buffer.p1Alt2(message.fps)
        buffer.p4Alt1(message.challengeB)
    }
}

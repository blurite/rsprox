package net.rsprox.protocol.rs3v950.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.SendPingReply
import net.rsprox.protocol.rs3v950.game.incoming.decoder.prot.GameClientProt

internal class SendPingReplyEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, SendPingReply> {
    override fun encode(
        buffer: JagByteBuf,
        message: SendPingReply,
    ) {
        buffer.p1Alt1(message.fps)
        buffer.p4(message.challengeA)
        buffer.p4Alt3(message.challengeB)
    }
}

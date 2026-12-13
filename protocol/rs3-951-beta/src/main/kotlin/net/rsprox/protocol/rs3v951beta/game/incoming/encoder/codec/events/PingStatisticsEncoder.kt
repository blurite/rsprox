package net.rsprox.protocol.rs3v951beta.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.PingStatistics
import net.rsprox.protocol.rs3v951beta.game.incoming.decoder.prot.GameClientProt

internal class PingStatisticsEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, PingStatistics> {
    override fun encode(
        buffer: JagByteBuf,
        message: PingStatistics,
    ) {
        buffer.p1(message.reserved)
        buffer.p2Alt1(message.latency)
        buffer.p1Alt2(message.fps)
    }
}

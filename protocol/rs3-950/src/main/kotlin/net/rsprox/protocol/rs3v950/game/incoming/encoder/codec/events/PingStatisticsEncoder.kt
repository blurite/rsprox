package net.rsprox.protocol.rs3v950.game.incoming.encoder.codec.events

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.incoming.model.events.PingStatistics
import net.rsprox.protocol.rs3v950.game.incoming.decoder.prot.GameClientProt

internal class PingStatisticsEncoder(
    override val prot: GameClientProt,
) : MessageEncoder<GameClientProt, PingStatistics> {
    override fun encode(
        buffer: JagByteBuf,
        message: PingStatistics,
    ) {
        buffer.p2Alt3(message.latency)
        buffer.p1(message.reserved)
        buffer.p1Alt1(message.fps)
    }
}

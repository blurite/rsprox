package net.rsprox.protocol.rs3v951.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridSetRowPinned
import net.rsprox.protocol.rs3v951.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.toInt

internal class TelemetryGridSetRowPinnedEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryGridSetRowPinned> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridSetRowPinned,
    ) {
        buffer.p1Alt1(message.row)
        buffer.p1(message.enabled.toInt())
        buffer.p1(message.group)
    }
}

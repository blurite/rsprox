package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridSetRowPinned
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.toInt

internal class TelemetryGridSetRowPinnedEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryGridSetRowPinned> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridSetRowPinned,
    ) {
        buffer.p1Alt1(message.enabled.toInt())
        buffer.p1Alt3(message.group)
        buffer.p1Alt3(message.row)
    }
}

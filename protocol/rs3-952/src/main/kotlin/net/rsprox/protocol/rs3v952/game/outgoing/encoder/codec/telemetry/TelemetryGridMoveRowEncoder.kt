package net.rsprox.protocol.rs3v952.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridMoveRow
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt

internal class TelemetryGridMoveRowEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryGridMoveRow> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridMoveRow,
    ) {
        buffer.p1(message.destination)
        buffer.p1Alt1(message.source)
        buffer.p1(message.group)
    }
}

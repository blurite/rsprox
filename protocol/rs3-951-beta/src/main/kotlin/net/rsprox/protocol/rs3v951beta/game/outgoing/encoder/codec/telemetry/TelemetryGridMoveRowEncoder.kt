package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridMoveRow
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class TelemetryGridMoveRowEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryGridMoveRow> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridMoveRow,
    ) {
        buffer.p1Alt3(message.source)
        buffer.p1Alt3(message.destination)
        buffer.p1Alt1(message.group)
    }
}

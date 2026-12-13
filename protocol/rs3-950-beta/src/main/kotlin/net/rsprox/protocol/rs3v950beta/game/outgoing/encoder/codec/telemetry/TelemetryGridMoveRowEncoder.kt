package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridMoveRow
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class TelemetryGridMoveRowEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryGridMoveRow> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridMoveRow,
    ) {
        buffer.p1Alt2(message.destination)
        buffer.p1Alt1(message.group)
        buffer.p1Alt2(message.source)
    }
}

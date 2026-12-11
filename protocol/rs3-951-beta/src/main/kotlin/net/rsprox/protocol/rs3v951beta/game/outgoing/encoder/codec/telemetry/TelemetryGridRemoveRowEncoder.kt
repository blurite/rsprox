package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridRemoveRow
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class TelemetryGridRemoveRowEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryGridRemoveRow> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridRemoveRow,
    ) {
        buffer.p1(message.row)
        buffer.p1Alt2(message.group)
    }
}

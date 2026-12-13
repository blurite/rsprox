package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridAddRow
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class TelemetryGridAddRowEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryGridAddRow> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridAddRow,
    ) {
        buffer.p1(message.index)
        buffer.p1Alt2(message.group)
        buffer.p4Alt1(message.id)
    }
}

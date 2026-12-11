package net.rsprox.protocol.rs3v951beta.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridMoveColumn
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt

internal class TelemetryGridMoveColumnEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryGridMoveColumn> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridMoveColumn,
    ) {
        buffer.p1Alt2(message.source)
        buffer.p1Alt1(message.destination)
        buffer.p1Alt1(message.group)
    }
}

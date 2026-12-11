package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridMoveColumn
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class TelemetryGridMoveColumnEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryGridMoveColumn> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridMoveColumn,
    ) {
        buffer.p1Alt3(message.group)
        buffer.p1Alt3(message.source)
        buffer.p1(message.destination)
    }
}

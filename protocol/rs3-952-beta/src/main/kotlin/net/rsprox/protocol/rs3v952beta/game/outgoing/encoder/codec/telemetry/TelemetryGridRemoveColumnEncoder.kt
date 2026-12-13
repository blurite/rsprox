package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridRemoveColumn
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class TelemetryGridRemoveColumnEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryGridRemoveColumn> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridRemoveColumn,
    ) {
        buffer.p1Alt1(message.column)
        buffer.p1Alt3(message.group)
    }
}

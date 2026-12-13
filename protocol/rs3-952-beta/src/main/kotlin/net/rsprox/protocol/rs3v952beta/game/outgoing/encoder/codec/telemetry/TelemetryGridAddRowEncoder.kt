package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridAddRow
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class TelemetryGridAddRowEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryGridAddRow> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridAddRow,
    ) {
        buffer.p1Alt3(message.index)
        buffer.p4Alt2(message.id)
        buffer.p1Alt1(message.group)
    }
}

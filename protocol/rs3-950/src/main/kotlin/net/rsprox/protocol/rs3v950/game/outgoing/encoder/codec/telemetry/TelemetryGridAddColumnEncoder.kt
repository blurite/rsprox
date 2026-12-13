package net.rsprox.protocol.rs3v950.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridAddColumn
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt

internal class TelemetryGridAddColumnEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryGridAddColumn> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridAddColumn,
    ) {
        buffer.p1(message.group)
        buffer.p4Alt2(message.id)
        buffer.p1(message.index)
    }
}

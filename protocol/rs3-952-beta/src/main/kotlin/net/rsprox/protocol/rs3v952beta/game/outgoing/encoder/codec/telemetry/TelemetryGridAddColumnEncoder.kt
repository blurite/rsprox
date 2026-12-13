package net.rsprox.protocol.rs3v952beta.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridAddColumn
import net.rsprox.protocol.rs3v952beta.game.outgoing.decoder.prot.GameServerProt

internal class TelemetryGridAddColumnEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryGridAddColumn> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridAddColumn,
    ) {
        buffer.p1Alt3(message.group)
        buffer.p1Alt2(message.index)
        buffer.p4(message.id)
    }
}

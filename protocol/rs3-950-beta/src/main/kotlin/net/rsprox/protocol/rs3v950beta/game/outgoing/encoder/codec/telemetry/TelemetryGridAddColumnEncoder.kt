package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridAddColumn
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt

internal class TelemetryGridAddColumnEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryGridAddColumn> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridAddColumn,
    ) {
        buffer.p1Alt1(message.group)
        buffer.p4(message.id)
        buffer.p1Alt3(message.index)
    }
}

package net.rsprox.protocol.rs3v950beta.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridSetRowPinned
import net.rsprox.protocol.rs3v950beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.toInt

internal class TelemetryGridSetRowPinnedEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryGridSetRowPinned> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridSetRowPinned,
    ) {
        buffer.p1Alt2(message.group)
        buffer.p1(message.row)
        buffer.p1Alt2(message.enabled.toInt())
    }
}

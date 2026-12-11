package net.rsprox.protocol.rs3v952.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryClearGridValue
import net.rsprox.protocol.rs3v952.game.outgoing.decoder.prot.GameServerProt

internal class TelemetryClearGridValueEncoder(
    override val prot: GameServerProt,
) : MessageEncoder<GameServerProt, TelemetryClearGridValue> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryClearGridValue,
    ) {
        buffer.p1Alt2(message.column)
        buffer.p1Alt3(message.row)
        buffer.p1Alt2(message.group)
    }
}

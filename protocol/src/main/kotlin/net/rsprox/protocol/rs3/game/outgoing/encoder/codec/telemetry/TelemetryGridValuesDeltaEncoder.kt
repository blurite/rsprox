package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridValuesDelta

@Consistent
public class TelemetryGridValuesDeltaEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, TelemetryGridValuesDelta> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridValuesDelta,
    ) {
        for (group in message.groups) {
            require(group.index in 0..Byte.MAX_VALUE)
            buffer.p1(group.index)
            for (row in group.rows) {
                require(row.index in 0..Byte.MAX_VALUE)
                buffer.p1(row.index)
                for (cell in row.cells) {
                    require(cell.column in 0..Byte.MAX_VALUE)
                    buffer.p1(cell.column)
                    buffer.p4(cell.value)
                }
                buffer.p1(END_OF_LIST)
            }
            buffer.p1(END_OF_LIST)
        }
        buffer.p1(END_OF_LIST)
    }

    private companion object {
        const val END_OF_LIST = -1
    }
}

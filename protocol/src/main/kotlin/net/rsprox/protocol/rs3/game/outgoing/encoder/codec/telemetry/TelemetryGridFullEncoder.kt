package net.rsprox.protocol.rs3.game.outgoing.encoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ServerProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.MessageEncoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridFull
import net.rsprox.protocol.toInt

@Consistent
public class TelemetryGridFullEncoder<P : ServerProt>(
    override val prot: P,
) : MessageEncoder<P, TelemetryGridFull> {
    override fun encode(
        buffer: JagByteBuf,
        message: TelemetryGridFull,
    ) {
        require(message.groups.size <= UByte.MAX_VALUE.toInt())
        buffer.p1(message.groups.size)
        for (group in message.groups) {
            require(group.rowIds.size == group.rows.size && group.rows.size <= MAX_ROWS)
            require(group.columnIds.size <= MAX_COLUMNS)
            require(group.rowIds.distinct().size == group.rows.size)
            require(group.columnIds.distinct().size == group.columnIds.size)
            buffer.p4(group.id)
            buffer.p1(group.rowIds.size)
            for (id in group.rowIds) {
                buffer.p4(id)
            }
            buffer.p1(group.columnIds.size)
            for (id in group.columnIds) {
                buffer.p4(id)
            }
            for (row in group.rows) {
                require(row.cells.size == group.columnIds.size)
                buffer.p1(row.pin)
                for (cell in row.cells) {
                    buffer.p1(cell.present)
                    if (cell.present != 0) {
                        buffer.p4(requireNotNull(cell.value))
                    }
                }
            }
        }
    }

    private companion object {
        const val MAX_ROWS = 40
        const val MAX_COLUMNS = 8
    }
}

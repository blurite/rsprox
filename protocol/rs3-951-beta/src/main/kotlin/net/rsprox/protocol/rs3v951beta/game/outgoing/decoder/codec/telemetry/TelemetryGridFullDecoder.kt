package net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.metadata.Consistent
import net.rsprox.protocol.ProxyMessageDecoder
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridFull
import net.rsprox.protocol.rs3v951beta.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.session.Session

@Consistent
internal class TelemetryGridFullDecoder : ProxyMessageDecoder<TelemetryGridFull> {
    override val prot: ClientProt = GameServerProt.TELEMETRY_GRID_FULL

    override fun decode(
        buffer: JagByteBuf,
        session: Session,
    ): TelemetryGridFull {
        val groupCount = buffer.g1()
        require(groupCount <= buffer.readableBytes() / MIN_GROUP_HEADER_SIZE) { "Truncated telemetry group headers" }
        val groups = List(groupCount) { readGroup(buffer) }
        return TelemetryGridFull(groups)
    }

    private fun readGroup(buffer: JagByteBuf): TelemetryGridFull.Group {
        val id = buffer.g4()
        val rowCount = buffer.g1()
        require(rowCount <= MAX_ROWS && rowCount <= buffer.readableBytes() / Int.SIZE_BYTES) {
            "Invalid telemetry row count"
        }
        val rowIds = List(rowCount) { buffer.g4() }
        val columnCount = buffer.g1()
        require(columnCount <= MAX_COLUMNS && columnCount <= buffer.readableBytes() / Int.SIZE_BYTES) {
            "Invalid telemetry column count"
        }
        val columnIds = List(columnCount) { buffer.g4() }
        require(rowIds.distinct().size == rowCount && columnIds.distinct().size == columnCount) {
            "Duplicate telemetry row/column key"
        }
        val rows = List(rowCount) { readRow(buffer, columnCount) }
        return TelemetryGridFull.Group(id, rowIds, columnIds, rows)
    }

    private fun readRow(
        buffer: JagByteBuf,
        columnCount: Int,
    ): TelemetryGridFull.Row {
        val pin = buffer.g1s()
        val cells =
            List(columnCount) {
                val present = buffer.g1()
                val value = if (present != 0) buffer.g4() else null
                TelemetryGridFull.Cell(present, value)
            }
        return TelemetryGridFull.Row(pin, cells)
    }

    private companion object {
        const val MIN_GROUP_HEADER_SIZE = Int.SIZE_BYTES + 2 * Byte.SIZE_BYTES
        const val MAX_ROWS = 40
        const val MAX_COLUMNS = 8
    }
}

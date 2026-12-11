package net.rsprox.protocol.rs3.game.outgoing.decoder.codec.telemetry

import net.rsprot.buffer.JagByteBuf
import net.rsprox.protocol.rs3.game.outgoing.model.telemetry.TelemetryGridValuesDelta

public object TelemetryGridValuesDeltaReader {
    public fun read(buffer: JagByteBuf): TelemetryGridValuesDelta {
        val groups = mutableListOf<TelemetryGridValuesDelta.Group>()
        while (true) {
            val group = buffer.g1s()
            if (group == END_OF_LIST) {
                break
            }
            require(group >= 0) { "Invalid telemetry group index $group" }
            groups += TelemetryGridValuesDelta.Group(group, readRows(buffer))
        }
        return TelemetryGridValuesDelta(groups)
    }

    private fun readRows(buffer: JagByteBuf): List<TelemetryGridValuesDelta.Row> {
        val rows = mutableListOf<TelemetryGridValuesDelta.Row>()
        while (true) {
            val row = buffer.g1s()
            if (row == END_OF_LIST) {
                break
            }
            require(row >= 0) { "Invalid telemetry row index $row" }
            rows += TelemetryGridValuesDelta.Row(row, readCells(buffer))
        }
        return rows
    }

    private fun readCells(buffer: JagByteBuf): List<TelemetryGridValuesDelta.Cell> {
        val cells = mutableListOf<TelemetryGridValuesDelta.Cell>()
        while (true) {
            val column = buffer.g1s()
            if (column == END_OF_LIST) {
                break
            }
            require(column >= 0) { "Invalid telemetry column index $column" }
            cells += TelemetryGridValuesDelta.Cell(column, buffer.g4())
        }
        return cells
    }

    private const val END_OF_LIST = -1
}

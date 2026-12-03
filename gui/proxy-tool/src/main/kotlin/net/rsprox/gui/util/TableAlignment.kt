package net.rsprox.gui.util

import javax.swing.JLabel
import javax.swing.JTable
import javax.swing.SwingConstants
import javax.swing.table.TableCellRenderer

internal fun JTable.centerTableColumns() {
    val headerRenderer =
        TableCellRenderer { table, value, selected, focused, row, column ->
            table.tableHeader.defaultRenderer
                .getTableCellRendererComponent(table, value, selected, focused, row, column)
                .apply { if (this is JLabel) horizontalAlignment = SwingConstants.CENTER }
        }
    for (column in columnModel.columns) {
        column.headerRenderer = headerRenderer
        val cellRenderer = column.cellRenderer ?: getDefaultRenderer(model.getColumnClass(column.modelIndex))
        if (cellRenderer is JLabel) cellRenderer.horizontalAlignment = SwingConstants.CENTER
    }
}

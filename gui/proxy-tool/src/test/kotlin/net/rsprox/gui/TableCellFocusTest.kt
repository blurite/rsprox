package net.rsprox.gui

import java.awt.Insets
import javax.swing.JComponent
import javax.swing.JTable
import javax.swing.SwingUtilities
import javax.swing.UIManager
import javax.swing.table.DefaultTableCellRenderer
import kotlin.test.Test
import kotlin.test.assertEquals

class TableCellFocusTest {
    @Test
    fun `RuneLite table cell padding stays fixed through selection and focus`() {
        SwingUtilities.invokeAndWait {
            val previousTheme = UIManager.getLookAndFeel()
            try {
                AppThemes.applyThemeEdt("RuneLite", updateWindows = false)
                val table = JTable(1, 1)
                val renderer = DefaultTableCellRenderer()

                fun insets(
                    selected: Boolean,
                    focused: Boolean,
                ): Insets {
                    val cell = renderer.getTableCellRendererComponent(table, "World 367", selected, focused, 0, 0)
                    return (cell as JComponent).insets
                }

                assertEquals(insets(false, false), insets(true, true))
                assertEquals(insets(false, false), insets(false, true))
            } finally {
                UIManager.setLookAndFeel(previousTheme)
            }
        }
    }
}

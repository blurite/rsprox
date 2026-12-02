package net.rsprox.gui.components

import com.formdev.flatlaf.extras.components.FlatCheckBox
import com.formdev.flatlaf.extras.components.FlatTextField
import net.rsprox.proxy.filters.UnmodifiablePropertyFilterSet
import net.rsprox.shared.filters.PropertyFilterSet
import net.rsprox.shared.filters.RegexFilter
import javax.swing.SwingUtilities
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class RegexFilterPanelTest {
    @Test
    fun `loading a saved filter preserves its options and only edits save`() {
        SwingUtilities.invokeAndWait {
            val savedFilter = RegexFilter("TEST", Regex("sample"), perLine = true)
            val changes = mutableListOf<Pair<RegexFilter, RegexFilter>>()
            val store =
                object : PropertyFilterSet by UnmodifiablePropertyFilterSet() {
                    override fun replaceRegexFilter(
                        oldRegexFilter: RegexFilter,
                        newRegexFilter: RegexFilter,
                    ) {
                        changes += oldRegexFilter to newRegexFilter
                    }
                }
            val panel = RegexFilterPanel(store, savedFilter)
            val textField = panel.components.filterIsInstance<FlatTextField>().single()
            val perLine = panel.components.filterIsInstance<FlatCheckBox>().single()

            assertEquals("sample", textField.text)
            assertTrue(perLine.isSelected)
            assertTrue(changes.isEmpty())

            textField.document.insertString(textField.document.length, "!", null)
            val (oldFilter, editedFilter) = changes.single()
            assertSame(savedFilter, oldFilter)
            assertEquals("sample!", editedFilter.regex.pattern)
            assertTrue(editedFilter.perLine)

            perLine.doClick(0)
            assertEquals(2, changes.size)
            assertSame(editedFilter, changes.last().first)
            assertFalse(changes.last().second.perLine)
        }
    }
}

package net.rsprox.gui

import com.formdev.flatlaf.extras.components.FlatLabel
import com.formdev.flatlaf.extras.components.FlatTriStateCheckBox
import net.rsprox.proxy.settings.DefaultSettingSetStore
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingCategory
import net.rsprox.shared.settings.SettingSet
import org.junit.jupiter.api.io.TempDir
import java.awt.Component
import java.awt.Container
import java.nio.file.Path
import javax.swing.JCheckBox
import javax.swing.JComboBox
import javax.swing.SwingUtilities
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.readText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SettingsSidePanelTest {
    @TempDir
    internal lateinit var directory: Path

    @Test
    fun `settings edits request a refresh after saving the whole change`() {
        SwingUtilities.invokeAndWait {
            val preferences = Setting.entries.filter { it.category == SettingCategory.PREFS }
            val setting = Setting.PREFER_SINGLE_QUOTE_ON_STRINGS
            val store = DefaultSettingSetStore(directory)
            store.create("Test")
            val savedChanges = mutableListOf<Map<Setting, Boolean>>()
            val panel =
                SettingsSidePanel(store) {
                    val saved = DefaultSettingSetStore.load(directory).getActive()
                    savedChanges += preferences.associateWith { saved[it] }
                }

            assertTrue(savedChanges.isEmpty())
            val quoteStyle =
                descendants(
                    panel,
                ).filterIsInstance<JCheckBox>().single { it.toolTipText == setting.tooltip }
            quoteStyle.doClick(0)
            assertEquals(true, savedChanges.single()[setting])

            val preferencesHeader = categoryHeader(panel, SettingCategory.PREFS)
            preferencesHeader.doClick(0)
            assertEquals(2, savedChanges.size)
            assertEquals(preferences.associateWith { preferencesHeader.isSelected }, savedChanges.last())
        }
    }

    @Test
    fun `every legacy dictionary combination opens without rewriting settings`() {
        SwingUtilities.invokeAndWait {
            val store = DefaultSettingSetStore(directory)
            val active = store.create("Test")
            val settingsFile = directory.listDirectoryEntries().single()
            val expectedModes =
                listOf(
                    "Custom only",
                    "Custom only",
                    "Official only",
                    "Official with custom fallback",
                    "Names off",
                    "Names off",
                    "Names off",
                    "Names off",
                )
            for ((bits, expected) in expectedModes.withIndex()) {
                val flags = listOf(bits and 4 != 0, bits and 2 != 0, bits and 1 != 0)
                active.set(dictionarySettings.zip(flags).toMap())
                val saved = settingsFile.readText()
                val panel =
                    SettingsSidePanel(DefaultSettingSetStore.load(directory)) { error("Unexpected refresh on load") }

                val dropdown = descendants(panel).filterIsInstance<JComboBox<*>>().single()
                assertEquals(expected, dropdown.selectedItem.toString())
                assertEquals(saved, settingsFile.readText())
                val oldTooltips = dictionarySettings.map { it.tooltip }
                assertTrue(descendants(panel).filterIsInstance<JCheckBox>().none { it.toolTipText in oldTooltips })
            }
        }
    }

    @Test
    fun `dictionary control uses the same left and right insets as the checkbox rows`() {
        SwingUtilities.invokeAndWait {
            val store = DefaultSettingSetStore(directory)
            store.create("Test")
            val panel = SettingsSidePanel(store) {}
            val dropdown = descendants(panel).filterIsInstance<JComboBox<*>>().single()
            val content = dropdown.parent.parent
            val labels = descendants(content).filterIsInstance<FlatLabel>()
            val dictionaryLabel = labels.single { it.labelFor === dropdown }
            val checkboxLabel = labels.single { it.text == Setting.EXACTMOVE_SUBTRACT_FIRST_DELAY.label }
            val checkbox =
                checkboxLabel.parent.components
                    .filterIsInstance<JCheckBox>()
                    .single()

            content.setSize(230, content.preferredSize.height)
            content.doLayout()
            dropdown.parent.doLayout()
            checkbox.parent.doLayout()

            val left = SwingUtilities.convertPoint(checkboxLabel, 0, 0, content).x
            val right = SwingUtilities.convertPoint(checkbox, checkbox.width, 0, content).x
            assertEquals(left, SwingUtilities.convertPoint(dictionaryLabel, 0, 0, content).x)
            assertEquals(left, SwingUtilities.convertPoint(dropdown, 0, 0, content).x)
            assertEquals(right, SwingUtilities.convertPoint(dropdown, dropdown.width, 0, content).x)
        }
    }

    @Test
    fun `changing dictionary mode saves once and bulk checkbox edits keep the mode`() {
        SwingUtilities.invokeAndWait {
            val store = DefaultSettingSetStore(directory)
            store.create("Test")
            val savedChanges = mutableListOf<List<Boolean>>()
            val panel =
                SettingsSidePanel(store) {
                    val saved = DefaultSettingSetStore.load(directory).getActive()
                    savedChanges += dictionaryFlags(saved)
                }
            val dropdown = descendants(panel).filterIsInstance<JComboBox<*>>().single()

            dropdown.selectedIndex = 0
            dropdown.selectedIndex = 1
            dropdown.selectedIndex = 2
            dropdown.selectedIndex = 3
            dropdown.selectedIndex = 3
            assertEquals(
                listOf(
                    listOf(true, true, true),
                    listOf(false, false, true),
                    listOf(false, true, false),
                    listOf(false, true, true),
                ),
                savedChanges,
            )

            categoryHeader(panel, SettingCategory.MISC).doClick(0)
            assertEquals(5, savedChanges.size)
            assertEquals(listOf(false, true, true), savedChanges.last())
            assertEquals("Official with custom fallback", dropdown.selectedItem.toString())
        }
    }

    private fun categoryHeader(
        panel: SettingsSidePanel,
        category: SettingCategory,
    ): FlatTriStateCheckBox {
        return descendants(panel).filterIsInstance<FlatTriStateCheckBox>().single { checkbox ->
            checkbox.parent.components
                .filterIsInstance<FlatLabel>()
                .any { it.text == category.label }
        }
    }

    private fun dictionaryFlags(settings: SettingSet): List<Boolean> {
        return dictionarySettings.map { settings[it] }
    }

    private fun descendants(container: Container): Sequence<Component> {
        return sequence {
            for (child in container.components) {
                yield(child)
                if (child is Container) yieldAll(descendants(child))
            }
        }
    }

    private companion object {
        val dictionarySettings =
            listOf(
                Setting.DISABLE_DICTIONARY_NAMES,
                Setting.USE_OFFICIAL_DICTIONARY,
                Setting.PREFER_OFFICIAL_DICTIONARY,
            )
    }
}

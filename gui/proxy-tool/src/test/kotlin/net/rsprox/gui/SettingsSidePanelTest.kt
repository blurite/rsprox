package net.rsprox.gui

import com.formdev.flatlaf.extras.components.FlatLabel
import com.formdev.flatlaf.extras.components.FlatTriStateCheckBox
import net.rsprox.proxy.settings.DefaultSettingSetStore
import net.rsprox.shared.settings.Setting
import net.rsprox.shared.settings.SettingCategory
import org.junit.jupiter.api.io.TempDir
import java.awt.Component
import java.awt.Container
import java.nio.file.Path
import javax.swing.JCheckBox
import javax.swing.SwingUtilities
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

            val preferencesHeader =
                descendants(panel).filterIsInstance<FlatTriStateCheckBox>().single { checkbox ->
                    checkbox.parent.components.filterIsInstance<FlatLabel>().any {
                        it.text ==
                            SettingCategory.PREFS.label
                    }
                }
            preferencesHeader.doClick(0)
            assertEquals(2, savedChanges.size)
            assertEquals(preferences.associateWith { preferencesHeader.isSelected }, savedChanges.last())
        }
    }

    private fun descendants(container: Container): Sequence<Component> {
        return sequence {
            for (child in container.components) {
                yield(child)
                if (child is Container) yieldAll(descendants(child))
            }
        }
    }
}

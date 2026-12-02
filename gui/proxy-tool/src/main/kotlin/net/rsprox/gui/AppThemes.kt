package net.rsprox.gui

import com.formdev.flatlaf.FlatLaf
import com.formdev.flatlaf.IntelliJTheme
import com.formdev.flatlaf.extras.FlatAnimatedLafChange
import com.formdev.flatlaf.intellijthemes.FlatAllIJThemes
import com.github.michaelbull.logging.InlineLogger
import net.rsprox.gui.util.KeyboardFocusIndicator
import java.awt.EventQueue
import javax.swing.UIManager
import javax.swing.UIManager.LookAndFeelInfo

public object AppThemes {
    private val log by lazy { InlineLogger() }

    public val THEMES: List<LookAndFeelInfo> =
        buildList {
            for (flatLafInfo in FlatAllIJThemes.INFOS) {
                if (flatLafInfo.isDark) {
                    add(flatLafInfo)
                }
            }
        }

    public fun applyTheme(name: String) {
        EventQueue.invokeLater {
            applyThemeEdt(name)
        }
    }

    public fun applyThemeEdt(
        name: String?,
        updateWindows: Boolean = true,
    ) {
        check(EventQueue.isDispatchThread()) { "Must be called on the EDT" }
        try {
            val animateChange = updateWindows && UIManager.getLookAndFeel() is FlatLaf
            val lafClass = THEMES.firstOrNull { it.name == name }?.className
            if (animateChange) {
                FlatAnimatedLafChange.showSnapshot()
            }
            if (lafClass != null) {
                UIManager.setLookAndFeel(lafClass)
            } else {
                // The L&F must be re-loaded every time or artefacting will occur
                UIManager.setLookAndFeel(
                    IntelliJTheme.createLaf(
                        IntelliJTheme(
                            App::class.java.getResourceAsStream(
                                "RuneLite.theme.json",
                            ),
                        ),
                    ),
                )
            }
            KeyboardFocusIndicator.install()
            installRsproxStyles()
            if (updateWindows) {
                FlatLaf.updateUI()
            }
            if (animateChange) {
                FlatAnimatedLafChange.hideSnapshotWithAnimation()
            }
        } catch (e: Throwable) {
            log.error(e) { "Failed to apply theme: $name" }
        }
    }

    private fun installRsproxStyles() {
        val ref = "\$"
        UIManager.put(
            "[style].rsproxHomeCard",
            "background: ${ref}Panel.background; border: 1,1,1,1,${ref}Button.borderColor",
        )
        UIManager.put(
            "[style].rsproxHomeCardHover",
            "background: ${ref}Button.hoverBackground; border: 1,1,1,1,${ref}Button.hoverBorderColor",
        )
        UIManager.put(
            "[style].rsproxHomeRow",
            "background: ${ref}Panel.background; border: 0,0,0,0",
        )
        UIManager.put(
            "[style].rsproxHomeRowHover",
            "background: ${ref}Button.hoverBackground; border: 0,0,0,0",
        )
        UIManager.put(
            "[style]Label.rsproxAccent",
            "foreground: ${ref}Button.focusedBorderColor",
        )
        UIManager.put(
            "[style]Label.rsproxMuted",
            "foreground: ${ref}Label.foreground",
        )
        UIManager.put(
            "[style]Button.rsproxLaunch",
            "background: ${ref}Button.focusedBorderColor; hoverBackground: tint(${ref}Button.focusedBorderColor,12%); pressedBackground: shade(${ref}Button.focusedBorderColor,12%); foreground: contrast(${ref}Button.focusedBorderColor,#1f1f1f,#fff); borderColor: ${ref}Button.focusedBorderColor; focusedBorderColor: ${ref}Button.focusedBorderColor; focusWidth: 1; innerFocusWidth: 0",
        )
        UIManager.put(
            "[style]Button.rsproxSponsor",
            "arc: 12; minimumHeight: 32; margin: 5,13,5,13; borderColor: mix(${ref}Panel.background,${ref}Label.foreground,75%); hoverBorderColor: #b85488; pressedBorderColor: #b85488; focusedBorderColor: #b85488; focusColor: #db61a2; hoverBackground: mix(${ref}Button.background,#db61a2,90%); focusWidth: 1; innerFocusWidth: 0",
        )
        UIManager.put(
            "[style]Button.rsproxSponsorDialog",
            "background: mix(${ref}Button.background,#db61a2,85%); borderColor: #80516b",
        )
        UIManager.put(
            "[style]Button.rsproxTargetImport",
            "foreground: ${ref}Button.focusedBorderColor; minimumWidth: 30; minimumHeight: 30; margin: 0,0,0,0; focusWidth: 1; innerFocusWidth: 0",
        )
        UIManager.put(
            "[style]Button.rsproxTabAction",
            "foreground: ${ref}Button.focusedBorderColor; background: ${ref}TabbedPane.background; hoverBackground: ${ref}Button.hoverBackground; pressedBackground: ${ref}Button.pressedBackground; borderColor: ${ref}TabbedPane.background; focusedBorderColor: ${ref}TabbedPane.background; minimumWidth: 62; minimumHeight: 26; margin: 0,8,0,8; focusWidth: 0; innerFocusWidth: 0",
        )
        UIManager.put(
            "[style]ToggleButton.rsproxFollow",
            "foreground: ${ref}Button.foreground; background: ${ref}Button.background; hoverBackground: ${ref}Button.hoverBackground; selectedBackground: ${ref}Button.focusedBorderColor; selectedForeground: contrast(${ref}Button.focusedBorderColor,#1f1f1f,#fff); borderColor: ${ref}Button.borderColor; focusedBorderColor: ${ref}Button.borderColor; minimumWidth: 82; minimumHeight: 28; focusWidth: 0; innerFocusWidth: 0",
        )
        UIManager.put(
            "[style]ToggleButton.rsproxFavourite",
            "minimumWidth: 0; minimumHeight: 26; margin: 2,7,2,7; arc: 0; selectedBackground: mix(${ref}Panel.background,${ref}Button.focusedBorderColor,90%); selectedForeground: ${ref}Button.focusedBorderColor; selectedBorderColor: ${ref}Button.focusedBorderColor; focusedSelectedBorderColor: ${ref}Button.focusedBorderColor; hoverSelectedBorderColor: ${ref}Button.focusedBorderColor; pressedSelectedBorderColor: ${ref}Button.focusedBorderColor; focusWidth: 1; innerFocusWidth: 0",
        )
        UIManager.put(
            "[style]ComboBox.rsproxLaunch",
            "focusWidth: 1; innerFocusWidth: 0",
        )
    }
}

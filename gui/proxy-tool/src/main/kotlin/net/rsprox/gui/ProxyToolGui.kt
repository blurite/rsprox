package net.rsprox.gui

import net.rsprox.gui.diagnostics.ApplicationConsole
import net.rsprox.gui.diagnostics.ApplicationErrors
import net.rsprox.gui.diagnostics.ErrorHistoryDialog
import net.rsprox.gui.dialogs.Dialogs
import net.rsprox.proxy.config.INSTANCE_LOCK_PATH
import net.rsprox.proxy.config.readSavedAppTheme
import java.awt.GraphicsEnvironment
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.io.IOException
import java.util.Locale
import javax.swing.ImageIcon
import javax.swing.SwingUtilities
import javax.swing.UIManager
import kotlin.system.exitProcess

public fun main(args: Array<String>) {
    if (!acquireInstanceLock()) return

    ApplicationConsole.install()
    ApplicationErrors.install()
    if (args.isNotEmpty()) {
        System.setProperty("net.rsprox.gui.args", args.joinToString("|"))
    }
    Locale.setDefault(Locale.US)
    try {
        val rspsJavConfigUrl = System.getenv("RSPS_JAVCONFIG_URL")
        val rspsModulus = System.getenv("RSPS_RSA")
        if (rspsJavConfigUrl != null) {
            requireNotNull(rspsModulus) { "Missing RSPS_RSA environment variable" }
        } else {
            require(rspsModulus == null) { "Missing RSPS_JAVCONFIG_URL environment variable" }
        }
        SplashScreen.stage(0.0, "Preparing", "Setting up environment")
        SplashScreen.initAsync()
        App.service.start(rspsJavConfigUrl, rspsModulus) { percentage, actionText, subActionText, progressText ->
            SplashScreen.stage(percentage, actionText, subActionText, progressText)
        }
    } catch (error: Throwable) {
        showStartupFailure(error)
        return
    }
    SwingUtilities.invokeLater {
        try {
            SplashScreen.stage(0.98, "Preparing", "Opening main window")
            // Disable icons in all trees.
            val emptyIcon = ImageIcon()
            UIManager.put("Tree.leafIcon", emptyIcon)
            UIManager.put("Tree.openIcon", emptyIcon)
            UIManager.put("Tree.closedIcon", emptyIcon)
            UIManager.put("Component.focusWidth", 0)
            UIManager.put("Component.innerOutlineWidth", 0)

            AppThemes.applyThemeEdt(App.service.getAppTheme(), updateWindows = false)

            val app = App()
            app.init()
            app.start()
        } catch (error: Throwable) {
            showStartupFailure(error)
        } finally {
            SplashScreen.stop()
        }
    }
}

private fun acquireInstanceLock(): Boolean {
    val acquired =
        try {
            AppInstanceLock.tryAcquire(INSTANCE_LOCK_PATH)
        } catch (e: IOException) {
            showStartupError(
                title = "Unable to start RSProx",
                message = "RSProx couldn't open its instance lock.\n${e.message}",
            )
            return false
        }

    if (!acquired) {
        showStartupError(
            title = "RSProx is already running",
            message = "Close the existing RSProx window and try again.",
        )
    }
    return acquired
}

private fun showStartupError(
    title: String,
    message: String,
) {
    SwingUtilities.invokeLater {
        AppThemes.applyThemeEdt(startupTheme(), updateWindows = false)
        Dialogs.showStartupError(title = title, message = message)
    }
}

private fun showStartupFailure(error: Throwable) {
    ApplicationErrors.report("RSProx failed to start", error)
    SplashScreen.stop()
    if (GraphicsEnvironment.isHeadless()) exitProcess(1)
    SwingUtilities.invokeLater {
        try {
            AppThemes.applyThemeEdt(startupTheme(), updateWindows = false)
            ErrorHistoryDialog(null, ApplicationErrors.history, "Unable to start RSProx").apply {
                addWindowListener(
                    object : WindowAdapter() {
                        override fun windowClosed(e: WindowEvent) {
                            exitProcess(1)
                        }
                    },
                )
                isVisible = true
            }
        } catch (dialogError: Throwable) {
            ApplicationErrors.report("Unable to display the startup error", dialogError)
            exitProcess(1)
        }
    }
}

private fun startupTheme(): String? =
    try {
        readSavedAppTheme()
    } catch (_: IOException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    } catch (_: SecurityException) {
        null
    }

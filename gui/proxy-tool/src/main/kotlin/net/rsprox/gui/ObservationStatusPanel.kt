package net.rsprox.gui

import com.formdev.flatlaf.FlatClientProperties
import com.formdev.flatlaf.extras.components.FlatButton
import net.miginfocom.swing.MigLayout
import net.rsprox.gui.diagnostics.ObserverDiagnostics
import net.rsprox.gui.diagnostics.ObserverDiagnosticsDialog
import net.rsprox.gui.linux.LinuxCapturePermissionDialog
import net.rsprox.gui.macos.MacCapturePermissionDialog
import net.rsprox.observer.ObservationStatus
import javax.swing.JPanel
import javax.swing.SwingUtilities

internal class ObservationStatusPanel(
    private val linux: Boolean = System.getProperty("os.name") == "Linux",
) : JPanel(MigLayout("ins 0, gap 6, hidemode 3", "[][][]", "[center]")) {
    private val label = ObservationStatusLabel()
    private var diagnostics: ObserverDiagnostics? = null
    private var diagnosticDialog: ObserverDiagnosticsDialog? = null
    private var captureEnabled = false
    private val details =
        FlatButton().apply {
            text = "Diagnostics…"
            buttonType = FlatButton.ButtonType.toolBarButton
            addActionListener {
                val current = diagnostics ?: return@addActionListener
                diagnosticDialog?.dispose()
                diagnosticDialog =
                    ObserverDiagnosticsDialog(
                        SwingUtilities.getWindowAncestor(this@ObservationStatusPanel),
                        current,
                    ).also {
                        it.isVisible = true
                    }
            }
        }
    private val enable =
        FlatButton().apply {
            text = "Enable capture…"
            isEnabled = false
            isFocusable = true
            toolTipText = "Review the permission needed to observe the game client."
            putClientProperty(
                FlatClientProperties.STYLE,
                "foreground: #e5b257; borderColor: #a97a2d; focusedBorderColor: #e5b257; arc: 8",
            )
            addActionListener {
                if (!captureEnabled) return@addActionListener
                if (linux) {
                    LinuxCapturePermissionDialog.show(this@ObservationStatusPanel)
                } else {
                    MacCapturePermissionDialog.show(this@ObservationStatusPanel)
                }
            }
        }

    init {
        isOpaque = false
        isVisible = false
        add(label)
        add(enable, "h 26!")
        add(details, "h 26!")
    }

    fun captureEnabled(enabled: Boolean) {
        captureEnabled = enabled
        enable.isEnabled = enabled
    }

    fun update(
        status: ObservationStatus?,
        message: String?,
        diagnostics: ObserverDiagnostics? = null,
    ) {
        this.diagnostics = diagnostics
        isVisible = status != null
        label.update(status, message, diagnostics?.latest?.kind)
        details.isVisible = diagnostics != null
        enable.isVisible =
            (linux || System.getProperty("os.name").startsWith("Mac")) &&
            status == ObservationStatus.PERMISSION_REQUIRED
        revalidate()
        repaint()
    }
}

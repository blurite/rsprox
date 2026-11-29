package net.rsprox.gui

import com.formdev.flatlaf.FlatClientProperties
import com.formdev.flatlaf.extras.components.FlatButton
import net.miginfocom.swing.MigLayout
import net.rsprox.gui.linux.LinuxCapturePermissionDialog
import net.rsprox.observer.ObservationStatus
import javax.swing.JPanel

internal class ObservationStatusPanel(
    private val linux: Boolean = System.getProperty("os.name") == "Linux",
) : JPanel(MigLayout("ins 0, gap 6, hidemode 3", "[][]", "[center]")) {
    private val label = ObservationStatusLabel()
    private val enable =
        FlatButton().apply {
            text = "Enable capture…"
            isFocusable = true
            toolTipText = "Review the Linux permission needed to observe the game client."
            putClientProperty(
                FlatClientProperties.STYLE,
                "foreground: #e5b257; borderColor: #a97a2d; focusedBorderColor: #e5b257; arc: 8",
            )
            addActionListener { LinuxCapturePermissionDialog.show(this@ObservationStatusPanel) }
        }

    init {
        isOpaque = false
        isVisible = false
        add(label)
        add(enable, "h 26!")
    }

    fun update(
        status: ObservationStatus?,
        message: String?,
    ) {
        isVisible = status != null
        label.update(status, message)
        enable.isVisible = linux && status == ObservationStatus.PERMISSION_REQUIRED
        revalidate()
        repaint()
    }
}

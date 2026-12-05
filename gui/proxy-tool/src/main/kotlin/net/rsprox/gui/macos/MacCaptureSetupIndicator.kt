package net.rsprox.gui.macos

import com.formdev.flatlaf.extras.components.FlatButton
import com.formdev.flatlaf.icons.FlatAbstractIcon
import net.rsprox.observer.ObservationStatus
import net.rsprox.observer.macos.MacCaptureService.SetupStatus
import java.awt.Color
import java.awt.Component
import java.awt.Graphics2D
import javax.swing.UIManager

internal class MacCaptureSetupIndicator : FlatButton() {
    private var action: (() -> Unit)? = null
    private var attention = false
    private var permissionInTab = false

    init {
        isVisible = false
        buttonType = ButtonType.toolBarButton
        icon =
            object : FlatAbstractIcon(12, 12, null) {
                override fun paintIcon(
                    component: Component?,
                    graphics: Graphics2D,
                ) {
                    graphics.color = UIManager.getColor("Actions.Yellow") ?: Color(0xe5a50a)
                    graphics.fillOval(2, 2, 8, 8)
                }
            }
        addActionListener { action?.invoke() }
    }

    fun update(
        state: SetupStatus?,
        action: () -> Unit,
    ) {
        this.action = action
        attention = state?.complete != true
        text =
            when {
                state == null -> "Checking capture setup…"
                state.debuggingAllowed == null -> "Check capture setup…"
                state.debuggingAllowed == true -> "Finish capture setup…"
                else -> "Set up capture…"
            }
        toolTipText = "Review macOS capture setup. You can also use Help → Capture…"
        isEnabled = state != null
        isVisible = attention && !permissionInTab
    }

    fun observationStatus(status: ObservationStatus?) {
        permissionInTab = status == ObservationStatus.PERMISSION_REQUIRED
        isVisible = attention && !permissionInTab
    }

    fun clear() {
        action = null
        attention = false
        isVisible = false
    }
}

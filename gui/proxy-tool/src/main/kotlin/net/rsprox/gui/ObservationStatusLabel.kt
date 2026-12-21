package net.rsprox.gui

import com.formdev.flatlaf.extras.components.FlatLabel
import com.formdev.flatlaf.icons.FlatAbstractIcon
import net.rsprox.observer.ObservationFailureKind
import net.rsprox.observer.ObservationStatus
import java.awt.Color
import java.awt.Component
import java.awt.Graphics2D
import javax.swing.BorderFactory
import javax.swing.UIManager

internal class ObservationStatusLabel : FlatLabel() {
    init {
        isVisible = false
        iconTextGap = 6
        border = BorderFactory.createEmptyBorder(0, 0, 0, 6)
    }

    fun update(
        status: ObservationStatus?,
        message: String?,
        failure: ObservationFailureKind? = null,
    ) {
        isVisible = status != null
        text =
            when (status) {
                ObservationStatus.PREPARING -> "Connecting…"
                ObservationStatus.WAITING_FOR_LOGIN_SCREEN -> "Return to login screen"
                ObservationStatus.PERMISSION_REQUIRED ->
                    if (System.getProperty("os.name").startsWith("Mac")) {
                        "macOS permissions required"
                    } else if (System.getProperty("os.name") == "Linux") {
                        "Linux permissions required"
                    } else {
                        "Capture permissions required"
                    }
                ObservationStatus.READY, ObservationStatus.DISCONNECTED -> "Waiting for login"
                ObservationStatus.STARTING -> "Starting recording…"
                ObservationStatus.LOGIN_SKIPPED -> "Login skipped · Waiting for next login"
                ObservationStatus.RECORDING -> "Recording"
                ObservationStatus.STOPPED -> "Capture stopped"
                ObservationStatus.FAILED -> failure?.label ?: "Capture failed"
                ObservationStatus.UNAVAILABLE -> "Client detected · Capture unavailable"
                null -> ""
            }
        icon = status?.let(::StatusIcon)
        toolTipText = message
    }

    private class StatusIcon(
        private val status: ObservationStatus,
    ) : FlatAbstractIcon(14, 14, null) {
        override fun paintIcon(
            component: Component?,
            graphics: Graphics2D,
        ) {
            val (key, fallback) =
                when (status) {
                    ObservationStatus.PREPARING,
                    ObservationStatus.STARTING,
                    ObservationStatus.LOGIN_SKIPPED,
                    ObservationStatus.PERMISSION_REQUIRED,
                    ObservationStatus.WAITING_FOR_LOGIN_SCREEN,
                    ->
                        "Actions.Yellow" to 0xE5A50A
                    ObservationStatus.READY, ObservationStatus.DISCONNECTED -> "Actions.Blue" to 0x4C9AFF
                    ObservationStatus.RECORDING -> "Actions.Green" to 0x57AB5A
                    ObservationStatus.FAILED -> "Actions.Red" to 0xE5534B
                    ObservationStatus.STOPPED, ObservationStatus.UNAVAILABLE ->
                        "Label.disabledForeground" to 0x8C8C8C
                }
            val color = UIManager.getColor(key) ?: Color(fallback)
            graphics.color = Color(color.red, color.green, color.blue, 40)
            graphics.fillOval(1, 1, 12, 12)
            graphics.color = color
            graphics.fillOval(4, 4, 6, 6)
        }
    }
}

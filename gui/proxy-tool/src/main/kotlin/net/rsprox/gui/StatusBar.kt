package net.rsprox.gui

import com.formdev.flatlaf.extras.components.FlatButton
import com.formdev.flatlaf.extras.components.FlatLabel
import com.formdev.flatlaf.extras.components.FlatSeparator
import com.formdev.flatlaf.icons.FlatAbstractIcon
import net.miginfocom.swing.MigLayout
import net.rsprox.gui.diagnostics.ApplicationErrors
import net.rsprox.gui.diagnostics.ErrorHistoryDialog
import net.rsprox.gui.diagnostics.ObserverDiagnostics
import net.rsprox.gui.macos.MacCaptureSetupIndicator
import net.rsprox.observer.ObservationStatus
import net.rsprox.observer.macos.MacCaptureService.SetupStatus
import java.awt.Color
import java.awt.Component
import java.awt.Graphics2D
import javax.swing.Icon
import javax.swing.JPanel
import javax.swing.SwingUtilities
import javax.swing.UIManager

public class StatusBar(
    transcriptionManager: TranscriptionManager,
) : JPanel() {
    private val observationStatus = ObservationStatusPanel()
    private val captureSetup = MacCaptureSetupIndicator()
    private var hasUser = false
    private val userLabel = createIconLabel(AppIcons.User)
    private val worldLabel = createIconLabel(AppIcons.Web)
    private val bandInLabel =
        FlatLabel().apply {
            horizontalAlignment = FlatLabel.RIGHT
        }
    private val bandOutLabel =
        FlatLabel().apply {
            horizontalAlignment = FlatLabel.RIGHT
        }
    private val errorButton =
        FlatButton().apply {
            buttonType = FlatButton.ButtonType.toolBarButton
            toolTipText = "Show error history"
            isVisible = false
            icon =
                object : FlatAbstractIcon(12, 12, null) {
                    override fun paintIcon(
                        c: Component,
                        g: Graphics2D,
                    ) {
                        g.color = UIManager.getColor("Actions.Red") ?: Color(0xD94C4C)
                        g.fillOval(2, 2, 8, 8)
                    }
                }
            addActionListener { showErrorHistory() }
        }
    private var errorDialog: ErrorHistoryDialog? = null
    private var errorSubscription: AutoCloseable? = null

    init {
        layout =
            MigLayout(
                "ins 0 n n n, hidemode 3",
                "[fill][fill][fill][fill][]push[fill][fill][fill]",
                "[bottom][]",
            )

        add(FlatSeparator(), "spanx, growx, wrap")

        add(captureSetup)
        add(observationStatus)
        add(userLabel)
        add(worldLabel)
        add(errorButton)
        add(TranscriptionStatusBarPanel(transcriptionManager))
        add(bandInLabel, "cell 6 1")
        add(bandOutLabel, "cell 7 1")

        updateUser("")
        updateWorld("")
        updateBandIn("")
        updateBandOut("")
    }

    override fun addNotify() {
        super.addNotify()
        errorSubscription =
            ApplicationErrors.history.subscribe { snapshot ->
                errorButton.text = if (snapshot.total == 1L) "1 error" else "${snapshot.total} errors"
                errorButton.isVisible = snapshot.total > 0
            }
    }

    override fun removeNotify() {
        errorSubscription?.close()
        errorSubscription = null
        super.removeNotify()
    }

    private fun showErrorHistory() {
        errorDialog?.takeIf { it.isDisplayable }?.let {
            it.toFront()
            return
        }
        val dialog = ErrorHistoryDialog(SwingUtilities.getWindowAncestor(this), ApplicationErrors.history)
        errorDialog = dialog
        dialog.isVisible = true
    }

    public fun updateUser(text: String) {
        hasUser = text.isNotBlank()
        userLabel.text = text.ifBlank { DEFAULT_USER_TEXT }
        userLabel.isVisible = hasUser || !observationStatus.isVisible
    }

    internal fun updateObservationStatus(
        status: ObservationStatus?,
        message: String? = null,
        diagnostics: ObserverDiagnostics? = null,
    ) {
        observationStatus.update(status, message, diagnostics)
        captureSetup.observationStatus(status)
        userLabel.isVisible = hasUser || !observationStatus.isVisible
    }

    internal fun updateMacCaptureSetup(
        state: SetupStatus?,
        open: () -> Unit,
    ) {
        captureSetup.update(state, open)
        revalidate()
        repaint()
    }

    internal fun clearMacCaptureSetup() {
        captureSetup.clear()
        revalidate()
        repaint()
    }

    internal fun automaticCaptureEnabled(enabled: Boolean) {
        observationStatus.captureEnabled(enabled)
    }

    public fun updateWorld(text: String) {
        worldLabel.isVisible = text.isNotBlank()
        worldLabel.text = text
    }

    public fun updateBandIn(bandIn: Int) {
        updateBandIn("Down: ${formatSpeed(bandIn)}")
    }

    private fun updateBandIn(text: String) {
        bandInLabel.isVisible = text.isNotBlank()
        bandInLabel.text = text
    }

    public fun updateBandOut(bandOut: Int) {
        updateBandOut("Up: ${formatSpeed(bandOut)}")
    }

    private fun updateBandOut(text: String) {
        bandOutLabel.isVisible = text.isNotBlank()
        bandOutLabel.text = text
    }

    public fun hideBandwidth() {
        bandInLabel.isVisible = false
        bandOutLabel.isVisible = false
    }

    private companion object {
        private const val DEFAULT_USER_TEXT = "Disconnected"

        private fun createIconLabel(icon: Icon): FlatLabel {
            val label = FlatLabel()
            label.icon = icon
            return label
        }

        private fun formatSpeed(speed: Int): String {
            return when {
                speed < 1024 -> "$speed B/S"
                speed < 1024 * 1024 -> "${speed / 1024} KB/S"
                else -> "${speed / (1024 * 1024)} MB/S"
            }
        }
    }
}

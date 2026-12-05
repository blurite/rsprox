package net.rsprox.gui.macos

import net.rsprox.observer.macos.MacCaptureService
import net.rsprox.observer.macos.MacCaptureService.ComponentStatus
import net.rsprox.observer.macos.MacCaptureService.SetupStatus
import java.awt.Component
import java.awt.Window
import java.util.prefs.Preferences
import javax.swing.RootPaneContainer
import javax.swing.SwingUtilities
import javax.swing.SwingWorker
import kotlin.concurrent.thread

/** One non-blocking setup check/window per application window. */
internal object MacCaptureSetupPrompt {
    private const val SESSION_KEY = "net.rsprox.gui.macos.captureSetup"

    fun start(
        owner: Window,
        indicator: (SetupStatus?, () -> Unit) -> Unit,
        showIncomplete: Boolean = false,
    ) = onMac {
        session(owner)?.let { session ->
            session.indicator = indicator
            session.controller.start(showIncomplete)
        }
    }

    fun stop(owner: Window) = onMac { session(owner, create = false)?.stop() }

    fun show(parent: Component) = onMac { session(parent, create = false)?.show() }

    fun permissionRequired(parent: Component) =
        onMac { session(parent, create = false)?.controller?.permissionRequired() }

    private fun onMac(action: () -> Unit) {
        if (!System.getProperty("os.name").startsWith("Mac")) return
        if (SwingUtilities.isEventDispatchThread()) action() else SwingUtilities.invokeLater(action)
    }

    private fun session(
        parent: Component,
        create: Boolean = true,
    ): Session? {
        val owner = parent as? Window ?: SwingUtilities.getWindowAncestor(parent) ?: return null
        val root = (owner as? RootPaneContainer)?.rootPane ?: return null
        val existing = root.getClientProperty(SESSION_KEY) as? Session
        if (existing != null || !create) return existing
        return Session(owner).also { root.putClientProperty(SESSION_KEY, it) }
    }

    private class Session(
        private val owner: Window,
    ) {
        var indicator: ((SetupStatus?, () -> Unit) -> Unit)? = null
        private var dialog: MacCapturePermissionDialog? = null
        val controller: MacCaptureSetupController =
            MacCaptureSetupController(
                MacCaptureService::setupStatus,
                Preferences.userNodeForPackage(MacCaptureSetupPrompt::class.java),
                onState = { state ->
                    if (owner.isDisplayable) {
                        indicator?.invoke(state, ::show)
                        dialog?.takeIf { it.isDisplayable }?.let {
                            if (state == null) it.checking() else it.update(state)
                        }
                    }
                },
                onShow = { state ->
                    if (owner.isDisplayable) {
                        val current =
                            dialog?.takeIf { it.isDisplayable }
                                ?: MacCapturePermissionDialog(owner, state, ::recheck).also { dialog = it }
                        current.isVisible = true
                        current.toFront()
                    }
                },
            )

        fun show() {
            dialog?.takeIf { it.isDisplayable }?.let {
                it.toFront()
                if (it.isBusy) return
            }
            controller.show()
        }

        fun stop() {
            controller.stop()
            dialog?.dispose()
            dialog = null
        }

        private fun recheck() {
            controller.refresh()
        }
    }
}

/** Setup progress survives Recovery, but users who have not started setup are never prompted on launch. */
internal class MacCaptureSetupController(
    private val probe: () -> SetupStatus,
    private val preferences: Preferences,
    private val onState: (SetupStatus?) -> Unit,
    private val onShow: (SetupStatus) -> Unit,
) {
    private var checking = false
    private var openWhenChecked = false
    private var automaticShown = false
    private var started = false
    private var resumeAfterRecovery = false
    private var showIncompleteWhenChecked = false
    private var generation = 0L
    private var worker: SwingWorker<SetupStatus, Unit>? = null

    fun start(showIncomplete: Boolean = false) {
        check(SwingUtilities.isEventDispatchThread())
        if (started) return
        started = true
        showIncompleteWhenChecked = showIncomplete
        resumeAfterRecovery = runCatching { preferences.getBoolean(PENDING_RECOVERY, false) }.getOrDefault(false)
        refresh()
    }

    fun stop() {
        check(SwingUtilities.isEventDispatchThread())
        started = false
        checking = false
        openWhenChecked = false
        showIncompleteWhenChecked = false
        automaticShown = false
        generation++
        worker?.cancel(true)
        worker = null
    }

    fun show() {
        check(SwingUtilities.isEventDispatchThread())
        if (!started) return
        openWhenChecked = true
        refresh()
    }

    fun permissionRequired() {
        check(SwingUtilities.isEventDispatchThread())
        if (!started || automaticShown) return
        automaticShown = true
        show()
    }

    fun refresh() {
        check(SwingUtilities.isEventDispatchThread())
        if (!started || checking) return
        checking = true
        val currentGeneration = generation
        onState(null)
        worker =
            object : SwingWorker<SetupStatus, Unit>() {
                override fun doInBackground(): SetupStatus = probe()

                override fun done() {
                    if (!started || generation != currentGeneration) return
                    worker = null
                    checking = false
                    val state =
                        runCatching { get() }.getOrElse {
                            SetupStatus(null, ComponentStatus.UNKNOWN, null, false)
                        }
                    if (resumeAfterRecovery && state.debuggingAllowed == true) {
                        resumeAfterRecovery = false
                        openWhenChecked = true
                        persistRecovery(false)
                    } else if (state.complete) {
                        persistRecovery(false)
                    }
                    if (showIncompleteWhenChecked && !state.complete) openWhenChecked = true
                    showIncompleteWhenChecked = false
                    onState(state)
                    if (openWhenChecked) {
                        openWhenChecked = false
                        automaticShown = true
                        if (state.debuggingAllowed == false) persistRecovery(true)
                        onShow(state)
                    }
                }
            }.also { it.execute() }
    }

    private fun persistRecovery(pending: Boolean) {
        runCatching {
            if (preferences.getBoolean(PENDING_RECOVERY, false) == pending) return
            preferences.putBoolean(PENDING_RECOVERY, pending)
        }.onSuccess {
            thread(isDaemon = true, name = "Capture setup preferences") { runCatching { preferences.flush() } }
        }
    }

    companion object {
        const val PENDING_RECOVERY = "macCaptureAwaitingRecovery"
    }
}

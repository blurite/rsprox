package net.rsprox.gui.capture

import net.rsprox.observer.ObservationStatus
import java.awt.Taskbar
import java.awt.Window
import javax.swing.SwingUtilities

/** Window-wide capture status, independent of the selected tab. All updates belong to the EDT. */
internal class CaptureTaskbarIndicator(
    private val display: (Taskbar.State) -> Unit,
) {
    constructor(window: Window) : this(WindowProgress(window)::display)

    private val clients = LinkedHashMap<Any, ObservationStatus>()
    private var state = Taskbar.State.OFF

    fun register(client: Any) {
        check(SwingUtilities.isEventDispatchThread())
        clients[client] = ObservationStatus.PREPARING
        refresh()
    }

    fun update(
        client: Any,
        status: ObservationStatus,
    ) {
        check(SwingUtilities.isEventDispatchThread())
        if (client !in clients) return
        if (status == ObservationStatus.STOPPED) {
            clients.remove(client)
        } else {
            clients[client] = status
        }
        refresh()
    }

    fun remove(client: Any) {
        check(SwingUtilities.isEventDispatchThread())
        clients.remove(client)
        refresh()
    }

    fun clear() {
        check(SwingUtilities.isEventDispatchThread())
        clients.clear()
        refresh()
    }

    private fun refresh() {
        val next =
            when {
                clients.values.any { it in BLOCKED } -> Taskbar.State.ERROR
                clients.values.any { it in WAITING } -> Taskbar.State.PAUSED
                else -> Taskbar.State.OFF
            }
        show(next)
    }

    private fun show(next: Taskbar.State) {
        if (state == next) return
        state = next
        display(next)
    }

    /** Unsupported desktops and taskbar failures must not interfere with capture. */
    private class WindowProgress(
        private val window: Window,
    ) {
        private var unavailable = false

        fun display(state: Taskbar.State) {
            if (unavailable || !window.isDisplayable) return
            try {
                if (!Taskbar.isTaskbarSupported()) {
                    unavailable = true
                    return
                }
                val taskbar = Taskbar.getTaskbar()
                if (!taskbar.isSupported(Taskbar.Feature.PROGRESS_STATE_WINDOW) ||
                    !taskbar.isSupported(Taskbar.Feature.PROGRESS_VALUE_WINDOW)
                ) {
                    unavailable = true
                    return
                }
                if (state != Taskbar.State.OFF) {
                    // This is a status cue, not an estimate of preparation progress.
                    taskbar.setWindowProgressValue(window, FULL_INDICATOR_FILL)
                }
                taskbar.setWindowProgressState(window, state)
            } catch (_: RuntimeException) {
                unavailable = true
            }
        }
    }

    private companion object {
        const val FULL_INDICATOR_FILL = 100
        val WAITING =
            setOf(
                ObservationStatus.PREPARING,
                ObservationStatus.WAITING_FOR_LOGIN_SCREEN,
                ObservationStatus.LOGIN_SKIPPED,
            )
        val BLOCKED =
            setOf(ObservationStatus.PERMISSION_REQUIRED, ObservationStatus.FAILED, ObservationStatus.UNAVAILABLE)
    }
}

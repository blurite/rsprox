package net.rsprox.gui.diagnostics

import net.rsprox.gui.AppProperties
import net.rsprox.observer.ObservationDiagnostic
import net.rsprox.observer.ObservationEvent
import net.rsprox.observer.ObservationStatus
import net.rsprox.observer.ObservedClientType
import net.rsprox.observer.TrafficDirection
import java.time.Instant
import java.util.ArrayDeque

/** An explicit allowlist of exportable metadata. Raw status messages and exceptions are never retained. */
internal class ObserverDiagnostics(
    private val clientType: ObservedClientType,
    private val pid: Long,
) {
    private data class Failure(
        val diagnostic: ObservationDiagnostic,
        var lastSeen: Instant,
        var occurrences: Long = 1,
    )

    private val started = Instant.now()
    private val states = ArrayDeque<Pair<Instant, ObservationStatus>>()
    private val failures = ArrayDeque<Failure>()
    private var sentBytes = 0L
    private var receivedBytes = 0L
    private var logins = 0L
    private var disconnects = 0L

    val latest: ObservationDiagnostic?
        @Synchronized get() = failures.peekLast()?.diagnostic

    @Synchronized
    fun status(status: ObservationStatus) {
        if (states.peekLast()?.second == status) return
        if (states.size == MAX_STATES) states.removeFirst()
        states.add(Instant.now() to status)
    }

    @Synchronized
    fun diagnostic(diagnostic: ObservationDiagnostic) {
        val previous = failures.peekLast()
        if (previous != null && previous.diagnostic.copy(timestamp = diagnostic.timestamp) == diagnostic) {
            previous.lastSeen = diagnostic.timestamp
            previous.occurrences++
            return
        }
        if (failures.size == MAX_FAILURES) failures.removeFirst()
        failures.add(Failure(diagnostic, diagnostic.timestamp))
    }

    @Synchronized
    fun event(event: ObservationEvent) {
        when (event) {
            is ObservationEvent.Bytes -> {
                if (event.direction == TrafficDirection.CLIENT_TO_SERVER) {
                    sentBytes += event.bytes.size
                } else {
                    receivedBytes += event.bytes.size
                }
            }
            is ObservationEvent.Login -> logins++
            is ObservationEvent.Disconnected -> disconnects++
        }
    }

    @Synchronized
    fun report(): String =
        buildString {
            appendLine("RSProx observer diagnostic report · schema 1")
            appendLine("RSProx version: ${AppProperties.version}")
            appendLine("Generated (UTC): ${Instant.now()}")
            appendLine("Observation started (UTC): $started")
            val os =
                System.getProperty("os.name").let {
                    when {
                        it.startsWith("Windows") -> "Windows"
                        it.startsWith("Mac") -> "macOS"
                        it == "Linux" -> "Linux"
                        else -> "Unknown"
                    }
                }
            val architecture =
                when (System.getProperty("os.arch")) {
                    "amd64", "x86_64" -> "x64"
                    "aarch64", "arm64" -> "ARM64"
                    else -> "Unknown"
                }
            val osVersion = System.getProperty("os.version").takeWhile { it in '0'..'9' || it == '.' }.take(40)
            appendLine("OS: $os ${osVersion.ifEmpty { "Unknown" }}")
            appendLine("RSProx architecture: $architecture")
            appendLine("RSProx Java: ${Runtime.version()}")
            appendLine("Client type: ${clientType.displayName}")
            appendLine("Client PID: $pid")
            appendLine("Current status: ${states.peekLast()?.second ?: ObservationStatus.PREPARING}")
            appendLine("Login contexts: $logins; disconnects: $disconnects")
            appendLine("Observed bytes: sent=$sentBytes; received=$receivedBytes")
            appendLine()
            if (failures.isEmpty()) {
                appendLine("No observation failure has been reported.")
            } else {
                failures.forEach { failure ->
                    val diagnostic = failure.diagnostic
                    appendLine("${diagnostic.timestamp} · ${diagnostic.kind} · ${diagnostic.stage}")
                    appendLine(diagnostic.kind.summary)
                    appendLine("Next step: ${diagnostic.kind.nextStep}")
                    appendLine("Occurrences: ${failure.occurrences}; last seen (UTC): ${failure.lastSeen}")
                    appendLine("Exception types: ${diagnostic.exceptionTypes.joinToString(" -> ")}")
                    diagnostic.nativeErrorCode?.let { appendLine("Windows error code: $it") }
                    diagnostic.linuxPtraceScope?.let { appendLine("Linux ptrace_scope: $it") }
                    diagnostic.macHelperMissing?.let { appendLine("macOS capture component unavailable: $it") }
                    diagnostic.frames.forEach { appendLine("  $it") }
                    appendLine()
                }
            }
            appendLine("Recent status changes (up to $MAX_STATES):")
            states.forEach { (time, state) -> appendLine("$time · $state") }
            appendLine()
            appendLine("This report excludes account details, paths, command lines, environment variables, logs,")
            appendLine("exception messages, network endpoints, packet contents and cipher material.")
        }

    private companion object {
        const val MAX_STATES = 64
        const val MAX_FAILURES = 16
    }
}

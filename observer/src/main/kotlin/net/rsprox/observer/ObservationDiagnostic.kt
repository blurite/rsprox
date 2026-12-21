package net.rsprox.observer

import com.sun.jna.platform.win32.Win32Exception
import net.rsprox.observer.linux.LinuxPermissionException
import net.rsprox.observer.macos.MacCaptureLossException
import net.rsprox.observer.macos.MacPermissionException
import java.io.IOException
import java.nio.file.AccessDeniedException
import java.time.Instant
import java.util.Collections
import java.util.IdentityHashMap

private const val RETRY_LOGIN = "Log out and log in again. RSProx will watch for the next login."

public enum class ObservationFailureKind(
    public val label: String,
    public val summary: String,
    public val nextStep: String,
) {
    PERMISSION(
        "Capture permissions required",
        "The operating system denied access required for observation.",
        "Check same-user access, capture permissions and data-folder permissions. Restart RSProx if capture has stopped.",
    ),
    CLIENT_LAYOUT(
        "Client layout unsupported",
        "RSProx could not recognize this client's required structures.",
        "Update RSProx. If this client still fails, share this diagnostic report with its client version.",
    ),
    RUNTIME(
        "Runtime setup failed",
        "The matching Java runtime or memory reader could not be prepared.",
        "Check internet access and data-folder permissions, then restart RSProx with the client at its login screen.",
    ),
    CAPTURE_LOSS(
        "Capture data lost",
        "Capture stopped because the network stream could no longer be reconstructed reliably.",
        "Log out, restart RSProx and wait for capture readiness before logging in. Share the report if this repeats.",
    ),
    LOGIN_CONTEXT(
        "Login context unavailable",
        "A valid login cipher context could not be recovered in time.",
        "Restart RSProx with the client at its login screen, wait for capture readiness, then log in.",
    ),
    LOGIN_NO_MATCH(
        "No matching login context",
        "No incoming cipher candidate matched the initial scene packet. RSProx skipped this login.",
        RETRY_LOGIN,
    ),
    LOGIN_AMBIGUOUS(
        "Ambiguous login context",
        "Multiple incoming cipher candidates matched the initial scene packet. RSProx skipped this login.",
        RETRY_LOGIN,
    ),
    LOGIN_INVALID(
        "Invalid login data",
        "RSProx skipped this login because the captured login data failed validation.",
        RETRY_LOGIN,
    ),
    LOGIN_BUFFER_LIMIT(
        "Login buffer full",
        "RSProx skipped this login because the pending login data exceeded the buffer limit.",
        RETRY_LOGIN,
    ),
    RECONNECT_UNAVAILABLE(
        "Reconnect unavailable",
        "RSProx skipped this reconnect because it had no matching previous login for this world.",
        RETRY_LOGIN,
    ),
    CAPTURE(
        "Traffic capture failed",
        "The network capture backend failed.",
        "Restart RSProx with the client at its login screen. If this repeats, share the diagnostic report.",
    ),
    DECODING(
        "Session decoding failed",
        "RSProx could not prepare or decode the observed session.",
        "Check that RSProx supports the game revision. Share the report if a fresh login still fails.",
    ),
    RECORDING(
        "Recording failed",
        "The observed session could not be saved.",
        "Check free disk space and data-folder permissions, then restart RSProx before a fresh login.",
    ),
    PREPARATION(
        "Client setup failed",
        "RSProx could not finish preparing this client for observation.",
        "Leave the client at its login screen and retry. Share the report if preparation still fails.",
    ),
}

public enum class ObservationStage {
    PREPARING_CLIENT,
    PROVISIONING_RUNTIME,
    STARTING_READER,
    ANALYZING_CLIENT,
    RECOVERING_LOGIN,
    CAPTURING_TRAFFIC,
    DECODING_SESSION,
    RECORDING_SESSION,
}

/** Messages are owned by the category; arbitrary exception text must never become exported diagnostics. */
public class ObservationException(
    public val kind: ObservationFailureKind,
    public val stage: ObservationStage,
    cause: Throwable? = null,
) : IOException(kind.summary, cause)

public inline fun <T> analyzeClientLayout(block: () -> T): T =
    try {
        block()
    } catch (error: ObservationException) {
        throw error
    } catch (error: Exception) {
        throw ObservationException(ObservationFailureKind.CLIENT_LAYOUT, ObservationStage.ANALYZING_CLIENT, error)
    }

/** Contains no throwable, exception messages, paths, command lines, packets or cipher state. */
public data class ObservationDiagnostic internal constructor(
    public val timestamp: Instant,
    public val kind: ObservationFailureKind,
    public val stage: ObservationStage,
    public val exceptionTypes: List<String>,
    public val frames: List<String>,
    public val nativeErrorCode: Int?,
    public val linuxPtraceScope: Int?,
    public val macHelperMissing: Boolean?,
) {
    public companion object {
        public fun from(
            error: Throwable,
            stage: ObservationStage,
        ): ObservationDiagnostic {
            val seen = Collections.newSetFromMap(IdentityHashMap<Throwable, Boolean>())
            val causes = ArrayList<Throwable>()
            var current: Throwable? = error
            while (current != null && causes.size < MAX_CAUSES && seen.add(current)) {
                causes.add(current)
                current = current.cause
            }
            val explicit = causes.filterIsInstance<ObservationException>().firstOrNull()
            val permission =
                causes.any {
                    it is MacPermissionException ||
                        it is LinuxPermissionException ||
                        it is AccessDeniedException ||
                        (it is Win32Exception && it.errorCode in setOf(5, 1314))
                }
            val kind =
                when {
                    explicit?.kind == ObservationFailureKind.RECORDING -> ObservationFailureKind.RECORDING
                    permission -> ObservationFailureKind.PERMISSION
                    causes.filterIsInstance<ObservationException>().any {
                        it.kind == ObservationFailureKind.PERMISSION
                    } -> ObservationFailureKind.PERMISSION
                    causes.any { it is MacCaptureLossException } -> ObservationFailureKind.CAPTURE_LOSS
                    explicit != null -> explicit.kind
                    stage == ObservationStage.DECODING_SESSION -> ObservationFailureKind.DECODING
                    stage == ObservationStage.RECORDING_SESSION -> ObservationFailureKind.RECORDING
                    stage == ObservationStage.CAPTURING_TRAFFIC -> ObservationFailureKind.CAPTURE
                    else -> ObservationFailureKind.PREPARATION
                }
            return ObservationDiagnostic(
                Instant.now(),
                kind,
                explicit?.stage ?: stage,
                causes.map { safeClass(it.javaClass.name) }.distinct(),
                causes
                    .flatMap { cause ->
                        cause.stackTrace.take(MAX_FRAMES_PER_CAUSE).map { frame ->
                            if (safeClass(frame.className) == "<external>") return@map "<external frame>"
                            val method =
                                frame.methodName.takeIf { it.length <= 120 && IDENTIFIER.matches(it) } ?: "<method>"
                            "${safeClass(frame.className)}#$method:${frame.lineNumber}"
                        }
                    }.distinct(),
                causes.filterIsInstance<Win32Exception>().firstOrNull()?.errorCode,
                causes.filterIsInstance<LinuxPermissionException>().firstOrNull()?.ptraceScope,
                causes.filterIsInstance<MacPermissionException>().firstOrNull()?.helperMissing,
            )
        }

        private const val MAX_CAUSES = 8
        private const val MAX_FRAMES_PER_CAUSE = 8
        private val IDENTIFIER = Regex("[A-Za-z0-9_$.<>]+")
        private val PREFIXES = listOf("net.rsprox.", "java.", "javax.", "sun.", "com.sun.jna.")

        private fun safeClass(name: String): String =
            name.takeIf { it.length <= 200 && IDENTIFIER.matches(it) && PREFIXES.any(it::startsWith) }
                ?: "<external>"
    }
}

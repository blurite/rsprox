package net.rsprox.observer

import java.nio.file.Path
import java.time.Instant

/** A PID is only an identity together with its creation time. */
public data class ProcessIdentity(
    public val pid: Long,
    public val startedAt: Instant,
)

public data class ObservedClient(
    public val identity: ProcessIdentity,
    public val executable: Path,
    public val type: ObservedClientType = ObservedClientType.RUNELITE,
    public val beta: Boolean = false,
)

public enum class ObservedClientType(
    public val displayName: String,
) {
    RUNELITE("RuneLite"),
    HDOS("HDOS"),
    NATIVE("Native"),
    RS3_OPENGL("RS3 (OpenGL)"),
    RS3_VULKAN("RS3 (Vulkan)"),
    ;

    public val isRs3: Boolean
        get() = this == RS3_OPENGL || this == RS3_VULKAN
}

public enum class ObservationStatus {
    PREPARING,
    PERMISSION_REQUIRED,
    READY,
    STARTING,
    RECORDING,
    DISCONNECTED,
    STOPPED,
    FAILED,
    UNAVAILABLE,
    WAITING_FOR_LOGIN_SCREEN,
    LOGIN_SKIPPED,
}

public enum class TrafficDirection {
    CLIENT_TO_SERVER,
    SERVER_TO_CLIENT,
}

public sealed class ObservationEvent {
    public class Bytes(
        public val connection: Long,
        public val direction: TrafficDirection,
        public val bytes: ByteArray,
    ) : ObservationEvent()

    public class Login(
        public val connection: Long,
        public val snapshot: LoginSnapshot,
    ) : ObservationEvent()

    public class Disconnected(
        public val connection: Long,
    ) : ObservationEvent()
}

public class LoginSnapshot(
    public val ciphers: List<IsaacSnapshot>,
    public val worldId: Int,
    public val worldHost: String,
    public val worldProperties: Int,
    public val masterIndexes: List<ByteArray>,
    public val cipherPaths: List<String> = emptyList(),
    public val js5Revision: Int? = null,
    public val incomingCipherIndex: Int? = null,
    public val endpointPort: Int = 43594,
    public val serverPrefixBytes: Int = 9,
)

/** Callbacks are serialized on the client worker, never the native debugger thread. */
public interface ObservationListener : AutoCloseable {
    public fun diagnostic(diagnostic: ObservationDiagnostic) {}

    public fun status(
        status: ObservationStatus,
        message: String,
    )

    public fun event(event: ObservationEvent)

    override fun close()
}

public fun interface ObservationListenerFactory {
    public fun create(
        client: ObservedClient,
        stop: () -> Unit,
    ): ObservationListener
}

public data class ObservationOptions(
    public val dataDirectory: Path,
    public val pollMillis: Long = 500,
    public val maximumBufferedBytes: Int = 8 * 1024 * 1024,
) {
    init {
        require(pollMillis in 100..5_000)
        require(maximumBufferedBytes in 1024 * 1024..64 * 1024 * 1024)
    }
}

package net.rsprox.observer

import net.rsprox.observer.windows.WindowsStartupPlan
import java.net.InetSocketAddress

/** Client-specific context acquisition, owned by the client's debugger worker. */
public interface LoginCapture : AutoCloseable {
    public val networkApi: String

    /** Native Windows startup evidence that must be confirmed before debugger attachment. */
    public val windowsStartup: WindowsStartupPlan?
        get() = null

    /** JVM clients without world metadata need the socket endpoint for cache/world resolution. */
    public val requiresConnectionAddress: Boolean
        get() = false

    public val loginRequestTypes: Set<Int>
        get() = setOf(16, 18)

    public val captureOnLoginRequest: Boolean
        get() = false

    /** Some native clients flush the clear login request before constructing both ciphers. */
    public fun captureReady(connection: Long): Boolean = true

    /** Native initialization entry relative to the executable base; absent for JVM heap capture. */
    public val initializationRva: Long?
        get() = null

    public val initializationPrefix: ByteArray
        get() = byteArrayOf()

    public fun loginStarted(connection: Long): Unit = Unit

    public fun initialized(
        seed: IntArray,
        state: ByteArray,
    ): Unit = error("This client does not use native cipher initialization capture.")

    public fun loginSent(
        connection: Long,
        endpoint: InetSocketAddress?,
        serverPrefixBytes: Int = 0,
    ): Unit = Unit

    public fun capture(connection: Long): LoginSnapshot

    /** Runs on the consumer after the debug event has resumed. */
    public fun validate(snapshot: LoginSnapshot): Unit = Unit

    public fun disconnected(connection: Long): Unit = Unit
}

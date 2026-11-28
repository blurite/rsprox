package net.rsprox.observer

import java.net.InetSocketAddress

/** Client-specific context acquisition, owned by the client's debugger worker. */
public interface LoginCapture : AutoCloseable {
    public val networkApi: String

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
    ): Unit = Unit

    public fun capture(connection: Long): LoginSnapshot

    /** Runs on the consumer after the debug event has resumed. */
    public fun validate(snapshot: LoginSnapshot): Unit = Unit

    public fun disconnected(connection: Long): Unit = Unit
}

package net.rsprox.observer

public interface ProcessDiscovery : AutoCloseable {
    public fun poll(): List<ObservedProcess>

    override fun close()
}

/** Used by client families whose executable analysis is unavailable on the current platform. */
public object EmptyProcessDiscovery : ProcessDiscovery {
    override fun poll(): List<ObservedProcess> = emptyList()

    override fun close(): Unit = Unit
}

package net.rsprox.observer

public interface ProcessDiscovery : AutoCloseable {
    public fun poll(): List<ObservedProcess>

    override fun close()
}

package net.rsprox.observer.internal

internal interface NetworkObserver : AutoCloseable {
    fun run()

    override fun close()
}

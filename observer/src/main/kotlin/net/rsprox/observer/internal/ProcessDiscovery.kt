package net.rsprox.observer.internal

import net.rsprox.observer.ObservedClient
import java.nio.file.Path

internal data class ClientProcess(
    val client: ObservedClient,
    val parentPid: Long,
    val jvmLibrary: Path,
    val clientJar: Path?,
    val repositoryEntries: List<String>,
)

internal interface ProcessDiscovery : AutoCloseable {
    fun poll(): List<ClientProcess>

    override fun close()
}

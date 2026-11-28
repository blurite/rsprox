package net.rsprox.observer.runelite.internal

import net.rsprox.observer.LoginCapture
import net.rsprox.observer.ObservationOptions
import net.rsprox.observer.ObservedClient
import net.rsprox.observer.ObservedProcess
import java.nio.file.Path

internal class RuneLiteProcess(
    client: ObservedClient,
    parentPid: Long,
    val jvmLibrary: Path,
    val clientJar: Path?,
    val repositoryEntries: List<String>,
) : ObservedProcess(client, parentPid) {
    override fun prepare(options: ObservationOptions): LoginCapture {
        val runtime = ReaderRuntime(options.dataDirectory.resolve("runtimes")).resolve(jvmLibrary)
        val reader = MemoryReader(this, runtime, options.dataDirectory.resolve("reader"))
        try {
            reader.prepare(this)
            return reader
        } catch (error: Exception) {
            reader.close()
            throw error
        }
    }
}

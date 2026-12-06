package net.rsprox.observer.jvm

import net.rsprox.observer.LoginCapture
import net.rsprox.observer.ObservationException
import net.rsprox.observer.ObservationFailureKind
import net.rsprox.observer.ObservationOptions
import net.rsprox.observer.ObservationStage
import net.rsprox.observer.ObservedClient
import net.rsprox.observer.ObservedProcess
import net.rsprox.observer.linux.LinuxMemory
import net.rsprox.observer.linux.LinuxProcesses
import java.nio.file.Path

public open class JvmProcess(
    client: ObservedClient,
    parentPid: Long,
    internal val jvmLibrary: Path,
    internal val clientJar: Path?,
    internal val repositoryEntries: List<String>,
    internal val startTicks: Long? = null,
    internal val analyze: (Path) -> ClientPlan,
    internal val repositoryKind: String = "runelite",
) : ObservedProcess(client, parentPid) {
    override fun prepare(options: ObservationOptions): LoginCapture {
        if (startTicks != null) {
            val pid = client.identity.pid.toInt()
            require(LinuxProcesses.startTicks(pid) == startTicks) { "Client process identity changed." }
            LinuxMemory.read(pid, LinuxProcesses.module(pid, "libjvm.so").base, 16)
        }
        val runtime =
            try {
                ReaderRuntime(options.dataDirectory.resolve("runtimes")).resolve(jvmLibrary)
            } catch (error: Exception) {
                throw ObservationException(ObservationFailureKind.RUNTIME, ObservationStage.PROVISIONING_RUNTIME, error)
            }
        val reader =
            try {
                MemoryReader(this, runtime, options.dataDirectory.resolve("reader"))
            } catch (error: Exception) {
                throw ObservationException(ObservationFailureKind.RUNTIME, ObservationStage.STARTING_READER, error)
            }
        try {
            reader.prepare(this)
            return reader
        } catch (error: Exception) {
            runCatching { reader.close() }.onFailure(error::addSuppressed)
            throw error
        }
    }
}

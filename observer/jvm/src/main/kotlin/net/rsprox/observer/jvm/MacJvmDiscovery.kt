package net.rsprox.observer.jvm

import net.rsprox.observer.LoginCapture
import net.rsprox.observer.ObservationOptions
import net.rsprox.observer.ObservedClient
import net.rsprox.observer.ObservedClientType
import net.rsprox.observer.ObservedProcess
import net.rsprox.observer.ProcessDiscovery
import net.rsprox.observer.ProcessIdentity
import net.rsprox.observer.macos.MacBroker
import net.rsprox.observer.macos.MacPermissionException
import net.rsprox.observer.macos.MacProcesses
import java.io.IOException
import java.nio.file.Path
import java.time.Instant

/** Cache non-candidates by creation time; a launcher is retried until its game JVM appears. */
public class MacJvmDiscovery(
    private val executables: Set<String>,
    private val type: ObservedClientType,
    private val identify: (MacProcesses.Process, List<String>) -> Archive?,
    private val analyze: (Path) -> ClientPlan,
    private val repositoryKind: String,
) : ProcessDiscovery {
    public data class Archive(
        public val path: Path?,
        public val repositoryEntries: List<String>,
    )

    private val inspected = HashMap<Long, Instant>()
    private val uid = MacProcesses.uid()

    override fun poll(): List<ObservedProcess> {
        val handles = ProcessHandle.allProcesses().use { it.toArray().map { value -> value as ProcessHandle } }
        val pids = handles.map { it.pid() }.toSet()
        inspected.keys.retainAll(pids)
        val result = ArrayList<ObservedProcess>()
        for (handle in handles) {
            try {
                val started = handle.info().startInstant().orElse(null) ?: continue
                if (inspected[handle.pid()] == started) continue
                val process = MacProcesses.inspect(handle.pid().toInt())
                val name = process.executable.fileName.toString()
                if (process.uid != uid || name !in executables) {
                    inspected[handle.pid()] = started
                    continue
                }
                val archive = identify(process, MacProcesses.arguments(process.pid))
                if (archive == null) {
                    if (name == "java") inspected[handle.pid()] = started
                    continue
                }
                val identity = ProcessIdentity(handle.pid(), process.startedAt)
                result.add(
                    object : ObservedProcess(ObservedClient(identity, process.executable, type), process.parentPid) {
                        override fun prepare(options: ObservationOptions): LoginCapture =
                            JvmProcess(
                                client,
                                parentPid,
                                jvm(process),
                                archive.path,
                                archive.repositoryEntries,
                                analyze = analyze,
                                repositoryKind = repositoryKind,
                            ).prepare(options)
                    },
                )
                inspected[handle.pid()] = started
            } catch (_: Exception) {
                // Process exit and incomplete launcher arguments are expected during discovery.
            }
        }
        return result
    }

    private fun jvm(process: MacProcesses.Process): Path {
        val deadline = System.nanoTime() + JVM_START_TIMEOUT_NANOS
        while (true) {
            try {
                return MacBroker.memory(process.pid, process.identity).use { Path.of(it.jvmLibrary) }
            } catch (error: IOException) {
                if (error is MacPermissionException ||
                    System.nanoTime() >= deadline ||
                    !process.sameInstance(MacProcesses.inspect(process.pid))
                ) {
                    throw error
                }
                // The native launcher can expose its arguments before loading libjvm.
                Thread.sleep(100)
            }
        }
    }

    override fun close(): Unit = inspected.clear()

    private companion object {
        const val JVM_START_TIMEOUT_NANOS = 10_000_000_000L
    }
}

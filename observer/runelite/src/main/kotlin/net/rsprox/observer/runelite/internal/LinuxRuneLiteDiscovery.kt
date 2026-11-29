package net.rsprox.observer.runelite.internal

import net.rsprox.observer.ObservedClient
import net.rsprox.observer.ObservedProcess
import net.rsprox.observer.ProcessDiscovery
import net.rsprox.observer.ProcessIdentity
import net.rsprox.observer.linux.LinuxMemory
import net.rsprox.observer.linux.LinuxProcesses
import java.nio.file.Files
import java.nio.file.Path

/** Cache inspected identities; only candidate JVMs need command-line and archive inspection. */
internal class LinuxRuneLiteDiscovery : ProcessDiscovery {
    private data class Entry(
        val ticks: Long,
        var inspected: Boolean = false,
    )

    private val entries = HashMap<Int, Entry>()

    override fun poll(): List<ObservedProcess> {
        val pids =
            Files.list(Path.of("/proc")).use { paths ->
                paths
                    .map { it.fileName.toString().toIntOrNull() ?: -1 }
                    .filter { it > 0 }
                    .toArray()
                    .map { it as Int }
                    .toSet()
            }
        entries.keys.retainAll(pids)
        val found = ArrayList<ObservedProcess>()
        for (pid in pids) {
            try {
                val ticks = LinuxProcesses.startTicks(pid)
                val entry = entries[pid]?.takeIf { it.ticks == ticks } ?: Entry(ticks).also { entries[pid] = it }
                if (entry.inspected) continue
                val executable = Files.readSymbolicLink(Path.of("/proc/$pid/exe"))
                val name = executable.fileName.toString()
                if (name != "java" && !name.contains("runelite", ignoreCase = true)) {
                    entry.inspected = true
                    continue
                }
                val process = LinuxProcesses.inspect(pid)
                if (process.uid != LinuxMemory.uid()) {
                    entry.inspected = true
                    continue
                }
                val arguments = LinuxProcesses.arguments(pid)
                if ("net.runelite.client.RuneLite" !in arguments &&
                    !(name.contains("runelite", true) && "-c" in arguments)
                ) {
                    entry.inspected = true
                    continue
                }
                val jvm = LinuxProcesses.module(pid, "libjvm.so")
                val jar = clientJar(pid) ?: continue
                found +=
                    RuneLiteProcess(
                        ObservedClient(ProcessIdentity(pid.toLong(), process.startedAt), executable),
                        process.parentPid,
                        jvm.path,
                        jar,
                        emptyList(),
                        process.startTicks,
                    )
                entry.inspected = true
            } catch (_: Exception) {
                // A launcher can still be loading the JVM, or exit between two /proc reads.
            }
        }
        return found
    }

    private fun clientJar(pid: Int): Path? {
        val jars = LinkedHashMap<String, Path>()
        Files.list(Path.of("/proc/$pid/fd")).use { descriptors ->
            descriptors.forEach { descriptor ->
                try {
                    val name = Files.readSymbolicLink(descriptor).toString().removeSuffix(" (deleted)")
                    if (Path
                            .of(name)
                            .fileName
                            .toString()
                            .matches(CLIENT_ARCHIVE)
                    ) {
                        jars[name] = descriptor
                    }
                } catch (_: Exception) {
                }
            }
        }
        // Unlinked replay archives remain readable through the client's actual open descriptor.
        return jars.values.singleOrNull()
    }

    override fun close() = entries.clear()

    private companion object {
        val CLIENT_ARCHIVE = Regex("injected-client-[^/]+\\.jar")
    }
}

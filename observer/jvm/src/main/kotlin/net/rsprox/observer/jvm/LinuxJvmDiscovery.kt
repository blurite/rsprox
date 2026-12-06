package net.rsprox.observer.jvm

import net.rsprox.observer.ObservedProcess
import net.rsprox.observer.ProcessDiscovery
import net.rsprox.observer.linux.LinuxMemory
import net.rsprox.observer.linux.LinuxProcesses
import java.nio.file.Files
import java.nio.file.Path

/** Inspects each process identity once; only matching launchers need archive and JVM inspection. */
public class LinuxJvmDiscovery(
    private val candidate: (String) -> Boolean,
    private val matches: (String, List<String>) -> Boolean,
    private val archiveName: Regex,
    private val create: (LinuxProcesses.Process, Path, Path) -> ObservedProcess,
) : ProcessDiscovery {
    private data class Entry(
        val ticks: Long,
        var inspected: Boolean = false,
    )

    private val entries = HashMap<Int, Entry>()
    private val uid = LinuxMemory.uid()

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
                val name =
                    Files
                        .readSymbolicLink(
                            Path.of("/proc/$pid/exe"),
                        ).fileName
                        .toString()
                        .removeSuffix(" (deleted)")
                if (!candidate(name)) {
                    entry.inspected = true
                    continue
                }
                val process = LinuxProcesses.inspect(pid)
                if (process.uid != uid || !matches(name, LinuxProcesses.arguments(pid))) {
                    entry.inspected = true
                    continue
                }
                val jvm = LinuxProcesses.module(pid, "libjvm.so")
                val jar = archive(pid) ?: continue
                found.add(create(process, jvm.path, jar))
                entry.inspected = true
            } catch (_: Exception) {
                // A launcher can still be loading its JVM/archive or exit between /proc reads.
            }
        }
        return found
    }

    private fun archive(pid: Int): Path? {
        val jars = LinkedHashMap<String, Path>()
        Files.list(Path.of("/proc/$pid/fd")).use { descriptors ->
            descriptors.forEach { descriptor ->
                try {
                    val name = Files.readSymbolicLink(descriptor).toString().removeSuffix(" (deleted)")
                    if (archiveName.matches(Path.of(name).fileName.toString())) jars[name] = descriptor
                } catch (_: Exception) {
                }
            }
        }
        return jars.values.singleOrNull()
    }

    override fun close(): Unit = entries.clear()
}

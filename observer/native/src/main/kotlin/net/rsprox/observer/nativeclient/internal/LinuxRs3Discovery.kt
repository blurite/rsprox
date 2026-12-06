package net.rsprox.observer.nativeclient.internal

import net.rsprox.observer.LoginCapture
import net.rsprox.observer.ObservationOptions
import net.rsprox.observer.ObservedClient
import net.rsprox.observer.ObservedClientType
import net.rsprox.observer.ObservedProcess
import net.rsprox.observer.ProcessDiscovery
import net.rsprox.observer.ProcessIdentity
import net.rsprox.observer.linux.LinuxMemory
import net.rsprox.observer.linux.LinuxProcesses
import java.nio.file.Files
import java.nio.file.Path

/** Inspect a same-user executable once per identity, including launchers which exec into the game. */
internal class LinuxRs3Discovery : ProcessDiscovery {
    private data class Entry(
        val ticks: Long,
        val executable: Path,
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
                val executableLink = Path.of("/proc/$pid/exe")
                val executable = Files.readSymbolicLink(executableLink)
                val ticks = LinuxProcesses.startTicks(pid)
                val entry =
                    entries[pid]?.takeIf { it.ticks == ticks && it.executable == executable }
                        ?: Entry(ticks, executable).also { entries[pid] = it }
                if (entry.inspected) continue
                if (executable.fileName
                        .toString()
                        .removeSuffix(" (deleted)")
                        .lowercase() !in EXECUTABLE_NAMES
                ) {
                    entry.inspected = true
                    continue
                }
                val process = LinuxProcesses.inspect(pid)
                if (process.uid != LinuxMemory.uid()) {
                    entry.inspected = true
                    continue
                }
                // The dynamic loader must have finished mapping libc before the helper starts.
                LinuxProcesses.module(pid, "libc.so.6")
                val plan = runCatching { locateLinuxNativeClient(executableLink) }.getOrNull()
                if (plan == null) {
                    entry.inspected = true
                    continue
                }
                val beta = LinuxProcesses.arguments(pid).any { "jav_config_beta.ws" in it }
                found +=
                    object : ObservedProcess(
                        ObservedClient(
                            ProcessIdentity(pid.toLong(), process.startedAt),
                            executable,
                            ObservedClientType.RS3_OPENGL,
                            beta,
                        ),
                        process.parentPid,
                    ) {
                        override fun prepare(options: ObservationOptions): LoginCapture {
                            require(LinuxProcesses.startTicks(pid) == ticks) { "Client process identity changed." }
                            LinuxMemory.read(pid, LinuxProcesses.executableBase(pid), 16)
                            return NativeLoginCapture(plan, rs3 = true, networkApi = "native-rs3")
                        }
                    }
                entry.inspected = true
            } catch (_: Exception) {
                // Clients can exit, change executable, or still be mapping their runtime libraries.
            }
        }
        return found
    }

    override fun close() = entries.clear()

    private companion object {
        val EXECUTABLE_NAMES = setOf("rs2client", "runescape")
    }
}

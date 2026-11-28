package net.rsprox.observer.windows

import com.sun.jna.Pointer
import com.sun.jna.ptr.IntByReference
import net.rsprox.observer.ObservedProcess
import net.rsprox.observer.ProcessDiscovery
import net.rsprox.observer.internal.windows.WindowsApi
import java.nio.file.Path

/** Cached query handles retain process identity even when a numeric PID is reused between polls. */
public class WindowsProcessDiscovery(
    private val executableNames: Set<String>,
    private val inspect: (ProcessInspection) -> ObservedProcess?,
) : ProcessDiscovery {
    private class Entry(
        val handle: Pointer,
        val executable: Path,
    ) {
        var inspected = false
    }

    private val entries = HashMap<Int, Entry>()
    private val owner = WindowsApi.owner(WindowsApi.kernel.GetCurrentProcess())

    override fun poll(): List<ObservedProcess> {
        val pids = processIds()
        val iterator = entries.iterator()
        while (iterator.hasNext()) {
            val (pid, entry) = iterator.next()
            if (pid !in pids || WindowsApi.kernel.WaitForSingleObject(entry.handle, 0) == 0) {
                WindowsApi.kernel.CloseHandle(entry.handle)
                iterator.remove()
            }
        }
        val found = ArrayList<ObservedProcess>()
        for (pid in pids) {
            val entry = entries[pid] ?: open(pid)?.also { entries[pid] = it } ?: continue
            if (entry.inspected) continue
            val name = entry.executable.fileName.toString()
            if (executableNames.none { it.equals(name, true) }) {
                entry.inspected = true
                continue
            }
            val process = WindowsApi.kernel.OpenProcess(0x410, false, pid) ?: continue
            try {
                if (!WindowsApi.owner(process).contentEquals(owner)) {
                    entry.inspected = true
                    continue
                }
                val inspection = ProcessInspection(process, entry.executable, pid.toLong() and 0xffff_ffffL)
                inspect(inspection)?.let(found::add)
                entry.inspected = true
            } catch (_: Exception) {
                // A process can exit or unload modules between any two queries.
            } finally {
                WindowsApi.kernel.CloseHandle(process)
            }
        }
        return found
    }

    private fun open(pid: Int): Entry? {
        val handle = WindowsApi.kernel.OpenProcess(0x101000, false, pid) ?: return null
        val path = CharArray(32768)
        val length = IntByReference(path.size)
        if (!WindowsApi.kernel.QueryFullProcessImageNameW(handle, 0, path, length)) {
            WindowsApi.kernel.CloseHandle(handle)
            return null
        }
        return Entry(handle, Path.of(String(path, 0, length.value)))
    }

    private fun processIds(): Set<Int> {
        var capacity = 1024
        while (capacity <= 65536) {
            val values = IntArray(capacity)
            val needed = IntByReference()
            WindowsApi.check(WindowsApi.kernel.K32EnumProcesses(values, values.size * 4, needed), "K32EnumProcesses")
            if (needed.value < values.size * 4) return values.take(needed.value / 4).filterTo(HashSet()) { it != 0 }
            capacity *= 2
        }
        throw IllegalStateException("Unexpected process count.")
    }

    override fun close() {
        entries.values.forEach { WindowsApi.kernel.CloseHandle(it.handle) }
        entries.clear()
    }
}

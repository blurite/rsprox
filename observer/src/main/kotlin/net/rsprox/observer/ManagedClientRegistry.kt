package net.rsprox.observer

import net.rsprox.observer.internal.windows.WindowsApi
import net.rsprox.observer.macos.MacProcesses
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

/** Explicit ownership of launched clients; observed processes are never registered here. */
public class ManagedClientRegistry {
    private class Entry(
        val identity: ProcessIdentity,
    ) {
        @Volatile var exitedAt: Instant? = null
    }

    private val processes = ConcurrentHashMap<Long, Entry>()

    public fun register(process: ProcessHandle) {
        registerOne(process)
        process.descendants().use { descendants -> descendants.forEach(::registerOne) }
    }

    private fun registerOne(process: ProcessHandle) {
        val identity = identity(process) ?: return
        val entry = Entry(identity)
        processes[process.pid()] = entry
        if (process.pid() != ProcessHandle.current().pid()) {
            process.onExit().thenRun { entry.exitedAt = Instant.now() }
        }
    }

    public fun owns(
        identity: ProcessIdentity,
        parentPid: Long,
    ): Boolean {
        val direct = processes[identity.pid]
        if (direct?.identity == identity) return true
        val parent = processes[parentPid] ?: return false
        if (identity.startedAt.isBefore(parent.identity.startedAt)) return false
        val currentParent = ProcessHandle.of(parentPid).orElse(null)
        val currentIdentity = currentParent?.let(::identity)
        if (currentIdentity != null && currentIdentity != parent.identity) {
            processes.remove(parentPid, parent)
            return false
        }
        val exitedAt = parent.exitedAt
        if (exitedAt != null && identity.startedAt.isAfter(exitedAt)) return false
        val child = ProcessHandle.of(identity.pid).orElse(null)
        if (child != null && identity(child) == identity) {
            register(child)
        } else {
            processes[identity.pid] = Entry(identity).also { it.exitedAt = Instant.now() }
        }
        return true
    }

    internal fun prune(now: Instant) {
        processes.entries.removeIf { (_, entry) ->
            entry.exitedAt?.isBefore(now.minusSeconds(60)) == true
        }
    }

    private fun identity(process: ProcessHandle): ProcessIdentity? {
        if (System.getProperty("os.name").startsWith("Mac")) {
            return runCatching {
                ProcessIdentity(
                    process.pid(),
                    MacProcesses.inspect(process.pid().toInt()).startedAt,
                )
            }.getOrNull()
        }
        if (System.getProperty("os.name").startsWith("Windows")) {
            val handle = WindowsApi.kernel.OpenProcess(0x1000, false, process.pid().toInt()) ?: return null
            return try {
                WindowsApi.identity(handle, process.pid())
            } finally {
                WindowsApi.kernel.CloseHandle(handle)
            }
        }
        return process
            .info()
            .startInstant()
            .orElse(null)
            ?.let { ProcessIdentity(process.pid(), it) }
    }
}

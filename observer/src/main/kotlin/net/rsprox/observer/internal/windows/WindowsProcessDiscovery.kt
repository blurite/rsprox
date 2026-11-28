package net.rsprox.observer.internal.windows

import com.sun.jna.Pointer
import com.sun.jna.ptr.IntByReference
import net.rsprox.observer.ObservedClient
import net.rsprox.observer.internal.ClientProcess
import net.rsprox.observer.internal.ProcessDiscovery
import java.nio.file.Files
import java.nio.file.Path

/** Cached query handles retain process identity even when a numeric PID is reused between polls. */
internal class WindowsProcessDiscovery : ProcessDiscovery {
    private class Entry(
        val handle: Pointer,
        val executable: Path,
    ) {
        var inspected = false
    }

    private val entries = HashMap<Int, Entry>()
    private val owner = WindowsApi.owner(WindowsApi.kernel.GetCurrentProcess())

    override fun poll(): List<ClientProcess> {
        val pids = processIds()
        val iterator = entries.iterator()
        while (iterator.hasNext()) {
            val (pid, entry) = iterator.next()
            if (pid !in pids || WindowsApi.kernel.WaitForSingleObject(entry.handle, 0) == 0) {
                WindowsApi.kernel.CloseHandle(entry.handle)
                iterator.remove()
            }
        }
        val found = ArrayList<ClientProcess>()
        for (pid in pids) {
            val entry = entries[pid] ?: open(pid)?.also { entries[pid] = it } ?: continue
            if (entry.inspected) continue
            val name = entry.executable.fileName.toString()
            if (!name.equals("RuneLite.exe", true) &&
                !name.equals("java.exe", true) &&
                !name.equals("javaw.exe", true)
            ) {
                entry.inspected = true
                continue
            }
            val process = WindowsApi.kernel.OpenProcess(0x410, false, pid) ?: continue
            try {
                if (!WindowsApi.owner(process).contentEquals(owner)) {
                    entry.inspected = true
                    continue
                }
                val arguments = WindowsApi.commandLine(process)
                val repository = forkClasspath(name, arguments)
                val jar = javaClientJar(arguments)
                if (repository.isEmpty() && jar == null) {
                    entry.inspected = true
                    continue
                }
                val jvm = WindowsApi.jvmLibrary(process) ?: continue
                val identity = WindowsApi.identity(process, pid.toLong() and 0xffff_ffffL)
                found +=
                    ClientProcess(
                        ObservedClient(identity, entry.executable),
                        WindowsApi.parentPid(process),
                        jvm,
                        jar,
                        repository,
                    )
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

    internal companion object {
        fun javaClientJar(arguments: List<String>): Path? {
            if ("net.runelite.client.RuneLite" !in arguments) return null
            val index = arguments.indexOfFirst { it == "-cp" || it == "-classpath" || it == "--class-path" }
            if (index < 0 || index + 1 >= arguments.size) return null
            return arguments[index + 1]
                .split(';')
                .map(Path::of)
                .filter {
                    it.fileName.toString().matches(Regex("injected-client-[^/\\\\]+\\.jar")) && Files.isRegularFile(it)
                }.distinct()
                .singleOrNull()
                ?.toAbsolutePath()
                ?.normalize()
        }

        fun forkClasspath(
            executable: String,
            arguments: List<String>,
        ): List<String> {
            if (!executable.equals("RuneLite.exe", true) || "-c" !in arguments) return emptyList()
            val separator = arguments.indexOf("--")
            val index = arguments.indexOf("--classpath")
            if (separator < 0 || index <= separator || index + 1 >= arguments.size) return emptyList()
            val names = arguments[index + 1].split(';')
            if (names.any {
                    it.isBlank() ||
                        it.contains('/') ||
                        it.contains('\\') ||
                        it.contains(':') ||
                        !it.endsWith(".jar")
                }
            ) {
                return emptyList()
            }
            return if (names.count { it.startsWith("injected-client-") } == 1) names else emptyList()
        }
    }
}

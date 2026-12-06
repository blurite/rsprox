package net.rsprox.observer.nativeclient.internal

import net.rsprox.observer.LoginCapture
import net.rsprox.observer.ObservationOptions
import net.rsprox.observer.ObservedClient
import net.rsprox.observer.ObservedClientType
import net.rsprox.observer.ObservedProcess
import net.rsprox.observer.ProcessDiscovery
import net.rsprox.observer.ProcessIdentity
import net.rsprox.observer.macos.MacBroker
import net.rsprox.observer.macos.MacProcesses
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.stream.Collectors

internal class MacNativeDiscovery(
    private val executableName: String,
    private val type: ObservedClientType,
    private val identify: (MacProcesses.Process) -> Boolean,
) : ProcessDiscovery {
    private val uid = MacProcesses.uid()
    private val inspected = HashMap<Long, MacProcesses.Process>()

    override fun poll(): List<ObservedProcess> {
        val processes = ProcessHandle.allProcesses().use { it.collect(Collectors.toList()) }
        inspected.keys.retainAll(processes.mapTo(HashSet(), ProcessHandle::pid))
        return processes.mapNotNull(::detect)
    }

    private fun detect(handle: ProcessHandle): ObservedProcess? {
        val info = handle.info()
        val executable = info.command().orElse(null)
        if (executable != null && !executable.endsWith("/$executableName")) return null

        val process =
            try {
                MacProcesses.inspect(handle.pid().toInt())
            } catch (_: IOException) {
                return null
            }
        if (process.uid != uid || process.executable.fileName.toString() != executableName) return null
        if (inspected.put(handle.pid(), process)?.sameInstance(process) == true || !identify(process)) return null

        val identity = ProcessIdentity(handle.pid(), process.startedAt)
        val client = ObservedClient(identity, process.executable, type)
        return object : ObservedProcess(client, process.parentPid) {
            override fun prepare(options: ObservationOptions): LoginCapture {
                val memory = MacBroker.executableMemory(process.pid, process.identity)
                try {
                    require(
                        process.sameInstance(MacProcesses.inspect(process.pid)),
                    ) { "Client process identity changed." }
                    val header = ByteBuffer.wrap(memory.read(memory.imageBase, 8)).order(ByteOrder.LITTLE_ENDIAN)
                    require(header.int == MACH_MAGIC_64) { "Invalid native client image header." }
                    val cpu = header.int
                    val architecture =
                        MacNativeArchitecture.entries.singleOrNull { it.cpu == cpu }
                            ?: error("Unsupported native macOS executable architecture.")
                    return if (type == ObservedClientType.NATIVE) {
                        MacOsrsLoginCapture(memory, locateMacOsrs(process.executable, architecture))
                    } else {
                        MacRs3LoginCapture(memory, locateMacRs3(process.executable, architecture))
                    }
                } catch (error: Exception) {
                    memory.close()
                    throw error
                }
            }
        }
    }

    override fun close(): Unit = inspected.clear()

    private companion object {
        const val MACH_MAGIC_64 = 0xfeedfacf.toInt()
    }
}

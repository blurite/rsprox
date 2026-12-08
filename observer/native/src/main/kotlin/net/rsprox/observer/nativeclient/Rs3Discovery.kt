package net.rsprox.observer.nativeclient

import net.rsprox.observer.EmptyProcessDiscovery
import net.rsprox.observer.LoginCapture
import net.rsprox.observer.ObservationOptions
import net.rsprox.observer.ObservedClient
import net.rsprox.observer.ObservedClientType
import net.rsprox.observer.ObservedProcess
import net.rsprox.observer.ProcessDiscovery
import net.rsprox.observer.nativeclient.internal.LinuxRs3Discovery
import net.rsprox.observer.nativeclient.internal.MacNativeDiscovery
import net.rsprox.observer.nativeclient.internal.NativeLoginCapture
import net.rsprox.observer.nativeclient.internal.linksOpenGl
import net.rsprox.observer.nativeclient.internal.locateNativeClient
import net.rsprox.observer.nativeclient.internal.locateWindowsStartup
import net.rsprox.observer.windows.WindowsProcessDiscovery
import java.nio.file.Files

public object Rs3Discovery {
    public fun create(): ProcessDiscovery {
        val os = System.getProperty("os.name")
        if (os == "Linux") return LinuxRs3Discovery()
        if (os.startsWith("Mac")) {
            return MacNativeDiscovery("rs2client", ObservedClientType.RS3_OPENGL) { linksOpenGl(it.executable) }
        }
        if (!os.startsWith("Windows")) return EmptyProcessDiscovery
        return WindowsProcessDiscovery(setOf("rs2client.exe")) { inspection ->
            // The launcher and engine share a filename. Only enroll an executable
            // containing the verified native cipher initializer.
            val plan =
                runCatching { locateNativeClient(inspection.executable) }.getOrNull()
                    ?: return@WindowsProcessDiscovery null
            val arguments = inspection.commandLine()
            val beta =
                arguments.any { it.contains("jav_config_beta.ws") } ||
                    inspection.executable.any { it.toString().equals("BETA", true) }
            val vulkan =
                Files.newInputStream(inspection.executable).use { input ->
                    val marker = "vkCreateInstance".toByteArray(Charsets.US_ASCII)
                    val buffer = ByteArray(SCAN_BUFFER_BYTES + marker.size)
                    var retained = 0
                    var found = false
                    while (!found) {
                        val count = input.read(buffer, retained, SCAN_BUFFER_BYTES)
                        if (count < 0) break
                        val length = retained + count
                        found =
                            (0..length - marker.size).any { offset ->
                                marker.indices.all { buffer[offset + it] == marker[it] }
                            }
                        retained = minOf(marker.size - 1, length)
                        buffer.copyInto(buffer, 0, length - retained, length)
                    }
                    found
                }
            val type = if (vulkan) ObservedClientType.RS3_VULKAN else ObservedClientType.RS3_OPENGL
            object : ObservedProcess(
                ObservedClient(inspection.identity, inspection.executable, type, beta),
                inspection.parentPid,
            ) {
                override fun prepare(options: ObservationOptions): LoginCapture =
                    NativeLoginCapture(plan, rs3 = true, windowsStartup = locateWindowsStartup(client.executable))
            }
        }
    }

    private const val SCAN_BUFFER_BYTES = 64 * 1024
}

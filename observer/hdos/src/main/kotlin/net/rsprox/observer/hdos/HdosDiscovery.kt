package net.rsprox.observer.hdos

import net.rsprox.observer.EmptyProcessDiscovery
import net.rsprox.observer.ObservedClient
import net.rsprox.observer.ObservedClientType
import net.rsprox.observer.ProcessDiscovery
import net.rsprox.observer.hdos.internal.HdosClientAnalyzer
import net.rsprox.observer.hdos.internal.LinuxHdosDiscovery
import net.rsprox.observer.hdos.internal.MacHdosDiscovery
import net.rsprox.observer.jvm.JvmProcess
import net.rsprox.observer.windows.WindowsProcessDiscovery
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

public object HdosDiscovery {
    public fun create(): ProcessDiscovery {
        if (System.getProperty("os.name") == "Linux") return LinuxHdosDiscovery()
        if (System.getProperty("os.name").startsWith("Mac")) return MacHdosDiscovery()
        if (!System.getProperty("os.name").startsWith("Windows")) return EmptyProcessDiscovery
        return WindowsProcessDiscovery(setOf("HDOS.exe", "java.exe", "javaw.exe")) { inspection ->
            val arguments = inspection.commandLine()
            val executable = inspection.executable.fileName.toString()
            val nativeLauncher = executable.equals("HDOS.exe", true)
            if (!nativeLauncher && "hdos.Main" !in arguments) return@WindowsProcessDiscovery null
            val index = arguments.indexOfFirst { it in setOf("-cp", "-classpath", "--class-path") }
            val jar =
                if (index >= 0 && index + 1 < arguments.size) {
                    arguments[index + 1]
                        .split(';')
                        .map(Path::of)
                        .singleOrNull {
                            it.fileName.toString() == "client-main.jar" && Files.isRegularFile(it)
                        }?.toAbsolutePath()
                        ?.normalize()
                } else {
                    null
                }
            if (jar == null && !nativeLauncher) return@WindowsProcessDiscovery null
            val jvm = inspection.jvmLibrary() ?: throw IOException("HDOS JVM is still loading.")
            JvmProcess(
                ObservedClient(inspection.identity, inspection.executable, ObservedClientType.HDOS),
                inspection.parentPid,
                jvm,
                jar,
                listOf("client-main.jar"),
                analyze = HdosClientAnalyzer::analyze,
                repositoryKind = "hdos",
            )
        }
    }
}

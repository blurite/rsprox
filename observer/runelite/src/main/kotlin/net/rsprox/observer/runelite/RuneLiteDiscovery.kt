package net.rsprox.observer.runelite

import net.rsprox.observer.ObservedClient
import net.rsprox.observer.ObservedClientType
import net.rsprox.observer.ProcessDiscovery
import net.rsprox.observer.runelite.internal.LinuxRuneLiteDiscovery
import net.rsprox.observer.runelite.internal.MacRuneLiteDiscovery
import net.rsprox.observer.runelite.internal.RuneLiteProcess
import net.rsprox.observer.windows.WindowsProcessDiscovery
import java.nio.file.Files
import java.nio.file.Path

public object RuneLiteDiscovery {
    public fun create(): ProcessDiscovery {
        if (System.getProperty("os.name") == "Linux") return LinuxRuneLiteDiscovery()
        if (System.getProperty("os.name").startsWith("Mac")) return MacRuneLiteDiscovery()
        return WindowsProcessDiscovery(setOf("RuneLite.exe", "java.exe", "javaw.exe")) { inspection ->
            val arguments = inspection.commandLine()
            val repository = Classpath.forkClasspath(inspection.executable.fileName.toString(), arguments)
            val jar = Classpath.javaClientJar(arguments)
            if (repository.isEmpty() && jar == null) return@WindowsProcessDiscovery null
            val jvm = inspection.jvmLibrary() ?: throw java.io.IOException("RuneLite JVM is still loading.")
            RuneLiteProcess(
                ObservedClient(inspection.identity, inspection.executable, ObservedClientType.RUNELITE),
                inspection.parentPid,
                jvm,
                jar,
                repository,
            )
        }
    }

    internal object Classpath {
        fun javaClientJar(arguments: List<String>): Path? {
            if ("net.runelite.client.RuneLite" !in arguments) return null
            val index = arguments.indexOfFirst { it == "-cp" || it == "-classpath" || it == "--class-path" }
            if (index < 0 || index + 1 >= arguments.size) return null
            return arguments[index + 1]
                .split(java.io.File.pathSeparatorChar)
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
            if ((!executable.equals("RuneLite.exe", true) && executable != "RuneLite") ||
                "-c" !in arguments
            ) {
                return emptyList()
            }
            val separator = arguments.indexOf("--")
            val index = arguments.indexOf("--classpath")
            if (separator < 0 || index <= separator || index + 1 >= arguments.size) return emptyList()
            val names = arguments[index + 1].split(java.io.File.pathSeparatorChar)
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

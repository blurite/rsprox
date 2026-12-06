package net.rsprox.observer.hdos.internal

import net.rsprox.observer.ObservedClientType
import net.rsprox.observer.ProcessDiscovery
import net.rsprox.observer.jvm.MacJvmDiscovery
import net.rsprox.observer.macos.MacProcesses
import java.io.File
import java.nio.file.Files
import java.nio.file.Path

internal class MacHdosDiscovery :
    ProcessDiscovery by MacJvmDiscovery(
        executables = setOf("HDOS", "java"),
        type = ObservedClientType.HDOS,
        identify = { process, arguments ->
            if (!MacProcesses.isHdos(process, arguments)) {
                null
            } else {
                val jar =
                    arguments
                        .zipWithNext()
                        .firstOrNull { (option, _) -> option in setOf("-cp", "-classpath", "--class-path") }
                        ?.second
                        ?.split(File.pathSeparatorChar)
                        ?.filter { it.endsWith("/client-main.jar") }
                        ?.map(Path::of)
                        ?.filter { it.isAbsolute && Files.isRegularFile(it) }
                        ?.distinct()
                        ?.singleOrNull()
                MacJvmDiscovery.Archive(jar, listOf("client-main.jar"))
            }
        },
        analyze = HdosClientAnalyzer::analyze,
        repositoryKind = "hdos",
    )

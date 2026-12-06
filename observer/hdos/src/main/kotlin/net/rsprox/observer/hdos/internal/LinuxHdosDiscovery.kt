package net.rsprox.observer.hdos.internal

import net.rsprox.observer.ObservedClient
import net.rsprox.observer.ObservedClientType
import net.rsprox.observer.ProcessDiscovery
import net.rsprox.observer.ProcessIdentity
import net.rsprox.observer.jvm.JvmProcess
import net.rsprox.observer.jvm.LinuxJvmDiscovery
import java.nio.file.Path

internal class LinuxHdosDiscovery :
    ProcessDiscovery by LinuxJvmDiscovery(
        candidate = { it == "java" || it.contains("hdos", ignoreCase = true) },
        matches = { name, arguments ->
            name.contains("hdos", ignoreCase = true) ||
                "hdos.Main" in arguments ||
                "hdos.Launcher" in arguments ||
                arguments.zipWithNext().any { (option, value) ->
                    option == "-jar" &&
                        Path
                            .of(value)
                            .fileName
                            .toString()
                            .equals("hdos-launcher.jar", ignoreCase = true)
                }
        },
        archiveName = Regex("client-main\\.jar"),
        create = { process, jvm, jar ->
            JvmProcess(
                ObservedClient(
                    ProcessIdentity(process.pid.toLong(), process.startedAt),
                    process.executable,
                    ObservedClientType.HDOS,
                ),
                process.parentPid,
                jvm,
                jar,
                emptyList(),
                process.startTicks,
                HdosClientAnalyzer::analyze,
                repositoryKind = "hdos",
            )
        },
    )

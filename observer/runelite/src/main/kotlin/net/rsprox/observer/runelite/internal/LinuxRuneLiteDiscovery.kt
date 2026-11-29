package net.rsprox.observer.runelite.internal

import net.rsprox.observer.ObservedClient
import net.rsprox.observer.ProcessDiscovery
import net.rsprox.observer.ProcessIdentity
import net.rsprox.observer.jvm.LinuxJvmDiscovery

internal class LinuxRuneLiteDiscovery :
    ProcessDiscovery by LinuxJvmDiscovery(
        candidate = { it == "java" || it.contains("runelite", ignoreCase = true) },
        matches = { name, arguments ->
            "net.runelite.client.RuneLite" in arguments || (name.contains("runelite", true) && "-c" in arguments)
        },
        archiveName = Regex("injected-client-[^/]+\\.jar"),
        create = { process, jvm, jar ->
            RuneLiteProcess(
                ObservedClient(ProcessIdentity(process.pid.toLong(), process.startedAt), process.executable),
                process.parentPid,
                jvm,
                jar,
                emptyList(),
                process.startTicks,
            )
        },
    )

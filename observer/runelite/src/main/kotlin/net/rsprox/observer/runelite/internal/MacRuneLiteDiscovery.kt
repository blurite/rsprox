package net.rsprox.observer.runelite.internal

import net.rsprox.observer.ObservedClientType
import net.rsprox.observer.ProcessDiscovery
import net.rsprox.observer.jvm.MacJvmDiscovery
import net.rsprox.observer.runelite.RuneLiteDiscovery

internal class MacRuneLiteDiscovery :
    ProcessDiscovery by MacJvmDiscovery(
        executables = setOf("RuneLite", "java"),
        type = ObservedClientType.RUNELITE,
        identify = { process, arguments ->
            val jar = RuneLiteDiscovery.Classpath.javaClientJar(arguments)
            val repository =
                RuneLiteDiscovery.Classpath.forkClasspath(
                    process.executable.fileName.toString(),
                    arguments,
                )
            if (jar == null && repository.isEmpty()) null else MacJvmDiscovery.Archive(jar, repository)
        },
        analyze = ClientJarAnalyzer::analyze,
        repositoryKind = "runelite",
    )

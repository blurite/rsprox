package net.rsprox.observer.runelite.internal

import net.rsprox.observer.ObservedClient
import net.rsprox.observer.jvm.JvmProcess
import java.nio.file.Path

internal class RuneLiteProcess(
    client: ObservedClient,
    parentPid: Long,
    jvmLibrary: Path,
    clientJar: Path?,
    repositoryEntries: List<String>,
    startTicks: Long? = null,
) : JvmProcess(client, parentPid, jvmLibrary, clientJar, repositoryEntries, startTicks, ClientJarAnalyzer::analyze)

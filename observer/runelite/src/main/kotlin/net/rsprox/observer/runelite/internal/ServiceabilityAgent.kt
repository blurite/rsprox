package net.rsprox.observer.runelite.internal

import java.io.ByteArrayInputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.util.Properties
import java.util.jar.JarEntry
import java.util.jar.JarFile
import java.util.jar.JarOutputStream
import java.util.zip.ZipInputStream

/** Preserves the official module's classes/resources; native debugging libraries are not required. */
internal object ServiceabilityAgent {
    fun extract(
        jmod: ByteArray,
        directory: Path,
    ): Path {
        if (jmod.size < 4 || !jmod.copyOfRange(0, 4).contentEquals(byteArrayOf(0x4a, 0x4d, 1, 0))) {
            throw IOException("Invalid Serviceability Agent module.")
        }
        val jar = directory.resolve("jdk.hotspot.agent.jar")
        val names = HashSet<String>()
        var expanded = 0L
        ZipInputStream(ByteArrayInputStream(jmod, 4, jmod.size - 4)).use { input ->
            JarOutputStream(Files.newOutputStream(jar, StandardOpenOption.CREATE_NEW)).use { output ->
                val buffer = ByteArray(65536)
                while (true) {
                    val entry = input.nextEntry ?: break
                    val name = entry.name
                    if (names.size >= 10_000 ||
                        !names.add(name) ||
                        name.startsWith('/') ||
                        name.contains('\\') ||
                        name.contains(':') ||
                        name.split('/').any { it == ".." }
                    ) {
                        throw IOException("Invalid Serviceability Agent archive entry.")
                    }
                    val isClass = !entry.isDirectory && name.startsWith("classes/")
                    val legal =
                        if (!entry.isDirectory && name.startsWith("legal/")) {
                            directory.resolve(name).also { Files.createDirectories(it.parent) }
                        } else {
                            null
                        }
                    if (isClass) output.putNextEntry(JarEntry(name.removePrefix("classes/")).apply { time = 0 })
                    val legalOutput = legal?.let { Files.newOutputStream(it, StandardOpenOption.CREATE_NEW) }
                    try {
                        while (true) {
                            if (Thread.currentThread().isInterrupted) throw InterruptedException()
                            val length = input.read(buffer)
                            if (length < 0) break
                            expanded += length
                            if (expanded >
                                64L * 1024 * 1024
                            ) {
                                throw IOException("Serviceability Agent module is too large.")
                            }
                            if (isClass) output.write(buffer, 0, length)
                            legalOutput?.write(buffer, 0, length)
                        }
                    } finally {
                        legalOutput?.close()
                    }
                    if (isClass) output.closeEntry()
                    input.closeEntry()
                }
            }
        }
        val required =
            listOf("classes/module-info.class", "classes/sa.properties", "classes/sun/jvm/hotspot/runtime/VM.class")
        if (!names.containsAll(required)) {
            throw IOException("Serviceability Agent classes are missing.")
        }
        return jar
    }

    fun matches(
        jar: Path,
        version: String,
    ): Boolean =
        try {
            Files.isRegularFile(jar) &&
                Files.size(jar) in 1..32L * 1024 * 1024 &&
                JarFile(jar.toFile()).use { archive ->
                    val entry = archive.getJarEntry("sa.properties") ?: return false
                    val properties = Properties().apply { archive.getInputStream(entry).use(::load) }
                    properties.getProperty("sun.jvm.hotspot.runtime.VM.saBuildVersion") == version &&
                        archive.getJarEntry("module-info.class") != null &&
                        archive.getJarEntry("sun/jvm/hotspot/runtime/VM.class") != null
                }
        } catch (_: IOException) {
            false
        }
}

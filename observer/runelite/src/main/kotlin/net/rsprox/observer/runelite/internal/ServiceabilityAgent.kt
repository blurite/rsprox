package net.rsprox.observer.runelite.internal

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.util.Properties
import java.util.jar.JarEntry
import java.util.jar.JarFile
import java.util.jar.JarOutputStream
import java.util.zip.ZipInputStream

/** Retains the SA Java classes/resources and normalizes only the Linux module target metadata. */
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
                    val descriptor =
                        if (name == "classes/module-info.class" && System.getProperty("os.name") == "Linux") {
                            ByteArrayOutputStream()
                        } else {
                            null
                        }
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
                            if (isClass) {
                                if (descriptor == null) {
                                    output.write(buffer, 0, length)
                                } else {
                                    require(descriptor.size() + length <= MAX_DESCRIPTOR_BYTES)
                                    descriptor.write(buffer, 0, length)
                                }
                            }
                            legalOutput?.write(buffer, 0, length)
                        }
                    } finally {
                        legalOutput?.close()
                    }
                    descriptor?.let { output.write(portableDescriptor(it.toByteArray())) }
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

    private fun portableDescriptor(bytes: ByteArray): ByteArray {
        // Matching SA distributions differ only in the module's target-platform constant.
        // Preserve constant-pool ordering and every other byte: java.base verifies the exact
        // Linux module hash, so removing the attribute or reserializing with ASM is insufficient.
        val result = ByteArrayOutputStream(bytes.size)
        DataInputStream(ByteArrayInputStream(bytes)).use { input ->
            DataOutputStream(result).use { output ->
                val magic = input.readInt()
                require(magic == CLASS_FILE_MAGIC)
                output.writeInt(magic)
                output.writeInt(input.readInt()) // Minor and major class-file versions.
                val count = input.readUnsignedShort()
                output.writeShort(count)
                var index = 1
                while (index < count) {
                    val tag = input.readUnsignedByte()
                    output.writeByte(tag)
                    when (tag) {
                        CONSTANT_UTF8 -> {
                            val value = ByteArray(input.readUnsignedShort()).also(input::readFully)
                            val replacement = if (value.contentEquals(WINDOWS_TARGET)) LINUX_TARGET else value
                            output.writeShort(replacement.size)
                            output.write(replacement)
                        }
                        CONSTANT_LONG, CONSTANT_DOUBLE -> {
                            output.writeLong(input.readLong())
                            index++
                        }
                        CONSTANT_CLASS, CONSTANT_STRING, CONSTANT_METHOD_TYPE, CONSTANT_MODULE, CONSTANT_PACKAGE ->
                            output.writeShort(input.readUnsignedShort())
                        CONSTANT_METHOD_HANDLE -> {
                            output.writeByte(input.readUnsignedByte())
                            output.writeShort(input.readUnsignedShort())
                        }
                        CONSTANT_INTEGER, CONSTANT_FLOAT, CONSTANT_FIELD_REF, CONSTANT_METHOD_REF,
                        CONSTANT_INTERFACE_METHOD_REF, CONSTANT_NAME_AND_TYPE,
                        CONSTANT_DYNAMIC, CONSTANT_INVOKE_DYNAMIC,
                        ->
                            output.writeInt(input.readInt())
                        else -> throw IOException("Invalid SA module descriptor constant.")
                    }
                    index++
                }
                output.write(input.readAllBytes())
            }
        }
        return result.toByteArray()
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

    private const val MAX_DESCRIPTOR_BYTES = 64 * 1024

    // JVMS 4.4 constant_pool tags; module-info has no executable methods.
    private const val CLASS_FILE_MAGIC = 0xcafe_babe.toInt()
    private const val CONSTANT_UTF8 = 1
    private const val CONSTANT_INTEGER = 3
    private const val CONSTANT_FLOAT = 4
    private const val CONSTANT_LONG = 5
    private const val CONSTANT_DOUBLE = 6
    private const val CONSTANT_CLASS = 7
    private const val CONSTANT_STRING = 8
    private const val CONSTANT_FIELD_REF = 9
    private const val CONSTANT_METHOD_REF = 10
    private const val CONSTANT_INTERFACE_METHOD_REF = 11
    private const val CONSTANT_NAME_AND_TYPE = 12
    private const val CONSTANT_METHOD_HANDLE = 15
    private const val CONSTANT_METHOD_TYPE = 16
    private const val CONSTANT_DYNAMIC = 17
    private const val CONSTANT_INVOKE_DYNAMIC = 18
    private const val CONSTANT_MODULE = 19
    private const val CONSTANT_PACKAGE = 20
    private val WINDOWS_TARGET = "windows-amd64".toByteArray(Charsets.US_ASCII)
    private val LINUX_TARGET = "linux-amd64".toByteArray(Charsets.US_ASCII)
}

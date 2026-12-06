package net.rsprox.observer.nativeclient.internal

import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Path

/** The current Mac RS3 engines are thin Mach-O executables, including the Apple silicon build. */
internal fun linksOpenGl(executable: Path): Boolean {
    if (!Files.isRegularFile(executable)) return false
    return try {
        Files.newInputStream(executable).use { input ->
            val header = input.readNBytes(MACH_HEADER_BYTES)
            if (header.size != MACH_HEADER_BYTES) return false
            val buffer = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN)
            if (buffer.getInt(0) != MACH_MAGIC_64 || buffer.getInt(FILE_TYPE_OFFSET) != MH_EXECUTE) return false
            val size = buffer.getInt(COMMAND_SIZE_OFFSET)
            val count = buffer.getInt(COMMAND_COUNT_OFFSET)
            if (size !in LOAD_COMMAND_HEADER_BYTES..MAX_COMMAND_BYTES) return false
            if (count !in 1..size / LOAD_COMMAND_HEADER_BYTES) return false
            val commands = input.readNBytes(size)
            if (commands.size != size) return false
            val table = ByteBuffer.wrap(commands).order(ByteOrder.LITTLE_ENDIAN)
            var offset = 0
            repeat(count) {
                if (offset > size - LOAD_COMMAND_HEADER_BYTES) return false
                val type = table.getInt(offset)
                val length = table.getInt(offset + Int.SIZE_BYTES)
                if (length !in LOAD_COMMAND_HEADER_BYTES..size - offset) return false
                if (type in DYLIB_COMMANDS && length > DYLIB_COMMAND_HEADER_BYTES) {
                    val start = table.getInt(offset + LOAD_COMMAND_HEADER_BYTES)
                    if (start in DYLIB_COMMAND_HEADER_BYTES until length) {
                        val name = String(commands, offset + start, length - start, Charsets.US_ASCII)
                        if (name.startsWith(OPEN_GL_FRAMEWORK)) return true
                    }
                }
                offset += length
            }
            false
        }
    } catch (_: IOException) {
        false
    }
}

private const val MACH_HEADER_BYTES = 32
private const val MACH_MAGIC_64 = 0xfeedfacf.toInt()
private const val MH_EXECUTE = 2
private const val FILE_TYPE_OFFSET = 12
private const val COMMAND_COUNT_OFFSET = 16
private const val COMMAND_SIZE_OFFSET = 20
private const val LOAD_COMMAND_HEADER_BYTES = 8
private const val DYLIB_COMMAND_HEADER_BYTES = 24
private const val MAX_COMMAND_BYTES = 64 * 1024
private const val OPEN_GL_FRAMEWORK = "/System/Library/Frameworks/OpenGL.framework/"
private const val LC_LOAD_DYLIB = 0xc
private const val LC_LOAD_WEAK_DYLIB = 0x80000018.toInt()
private const val LC_REEXPORT_DYLIB = 0x8000001f.toInt()
private const val LC_LOAD_UPWARD_DYLIB = 0x80000023.toInt()
private val DYLIB_COMMANDS = setOf(LC_LOAD_DYLIB, LC_LOAD_WEAK_DYLIB, LC_REEXPORT_DYLIB, LC_LOAD_UPWARD_DYLIB)

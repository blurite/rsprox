package net.rsprox.proxy.binary

import io.netty.buffer.ByteBuf
import io.netty.buffer.Unpooled
import net.rsprot.buffer.extensions.toJagByteBuf
import java.nio.file.Files
import java.nio.file.Path

public fun BinaryHeader.isRuneScape3(): Boolean =
    when (clientName) {
        // Recordings made before renderer metadata was added remain supported.
        "RS3 Native", "RS3 Native (OpenGL)", "RS3 Native (Vulkan)" -> true
        else -> false
    }

/** Inspect the header without loading the entire packet stream for a GUI file choice. */
public fun readBinaryHeader(path: Path): BinaryHeader {
    Files.newInputStream(path).use { input ->
        val prefix = input.readNBytes(4096)
        return try {
            decodeAndRelease(Unpooled.wrappedBuffer(prefix))
        } catch (error: RuntimeException) {
            if (prefix.size < 4096) throw error
            val remaining = input.readNBytes(MAX_BINARY_HEADER_BYTES - prefix.size)
            if (remaining.isEmpty()) throw error
            decodeAndRelease(Unpooled.wrappedBuffer(prefix, remaining))
        }
    }
}

internal const val MAX_BINARY_HEADER_BYTES: Int = 1024 * 1024

internal fun decodeBinaryHeader(buffer: ByteBuf): BinaryHeader = BinaryHeader.decode(buffer.toJagByteBuf())

private fun decodeAndRelease(buffer: ByteBuf): BinaryHeader =
    try {
        decodeBinaryHeader(buffer)
    } finally {
        buffer.release()
    }

internal fun BinaryHeader.isOldSchoolRuneScape(): Boolean = !isRuneScape3() && worldHost.endsWith(".runescape.com")

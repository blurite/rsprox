package net.rsprox.observer.runelite.internal

import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayInputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.charset.StandardCharsets
import java.util.zip.CRC32
import java.util.zip.Inflater
import java.util.zip.InflaterInputStream

/** Reads a single bounded ZIP entry without downloading the surrounding archive. */
internal class RemoteZip(
    private val http: OkHttpClient,
    private val request: Request,
    private val size: Long,
) {
    internal class RangesUnavailable : IOException("The download server does not support byte ranges.")

    private data class Entry(
        val name: String,
        val flags: Int,
        val method: Int,
        val crc: Long,
        val compressed: Long,
        val expanded: Long,
        val offset: Long,
    )

    fun read(suffix: String): ByteArray {
        val tailSize = minOf(size, 65557).toInt()
        val tail = buffer(range(size - tailSize, tailSize))
        val end =
            (tailSize - 22 downTo 0).firstOrNull {
                tail.getInt(it) == 0x06054b50 && it + 22 + tail.u16(it + 20) == tailSize
            } ?: throw IOException("ZIP directory is missing.")
        checkZip(tail.u16(end + 4) == 0 && tail.u16(end + 6) == 0)
        val count = tail.u16(end + 10)
        checkZip(count in 1..30_000 && count == tail.u16(end + 8))
        val directorySize = tail.u32(end + 12)
        val directoryOffset = tail.u32(end + 16)
        checkZip(directorySize in 46..MAX_DIRECTORY_BYTES.toLong())
        checkZip(directoryOffset + directorySize == size - tailSize + end)
        val directory =
            if (directoryOffset >= size - tailSize) {
                buffer(tail.array().copyOfRange((directoryOffset - size + tailSize).toInt(), end))
            } else {
                buffer(range(directoryOffset, directorySize.toInt()))
            }
        var position = 0
        var selected: Entry? = null
        repeat(count) {
            checkZip(position <= directory.limit() - 46 && directory.getInt(position) == 0x02014b50)
            val nameLength = directory.u16(position + 28)
            val endPosition = position + 46 + nameLength + directory.u16(position + 30) + directory.u16(position + 32)
            checkZip(endPosition <= directory.limit() && directory.u16(position + 34) == 0)
            val name = String(directory.array(), position + 46, nameLength, StandardCharsets.UTF_8)
            if (name.endsWith(suffix)) {
                checkZip(selected == null)
                selected =
                    Entry(
                        name,
                        directory.u16(position + 8),
                        directory.u16(position + 10),
                        directory.u32(position + 16),
                        directory.u32(position + 20),
                        directory.u32(position + 24),
                        directory.u32(position + 42),
                    )
            }
            position = endPosition
        }
        checkZip(position == directory.limit())
        val entry = selected ?: throw IOException("The JDK archive does not contain the Serviceability Agent.")
        checkZip(entry.flags and 1 == 0 && entry.method in listOf(0, 8))
        checkZip(entry.compressed in 1..MAX_ENTRY_BYTES.toLong() && entry.expanded in 1..MAX_ENTRY_BYTES.toLong())
        val header = buffer(range(entry.offset, 30))
        checkZip(header.getInt(0) == 0x04034b50 && header.u16(6) == entry.flags && header.u16(8) == entry.method)
        val nameLength = header.u16(26)
        val prefixLength = nameLength + header.u16(28)
        checkZip(entry.offset + 30 + prefixLength + entry.compressed <= directoryOffset)
        val payload = range(entry.offset + 30, prefixLength + entry.compressed.toInt())
        checkZip(String(payload, 0, nameLength, StandardCharsets.UTF_8) == entry.name)
        val compressed = ByteArrayInputStream(payload, prefixLength, entry.compressed.toInt())
        val bytes =
            if (entry.method == 0) {
                compressed.readAllBytes()
            } else {
                val inflater = Inflater(true)
                try {
                    InflaterInputStream(compressed, inflater)
                        .use { it.readNBytes(entry.expanded.toInt() + 1) }
                        .also { checkZip(inflater.finished()) }
                } finally {
                    inflater.end()
                }
            }
        checkZip(bytes.size.toLong() == entry.expanded && CRC32().apply { update(bytes) }.value == entry.crc)
        return bytes
    }

    private fun range(
        offset: Long,
        length: Int,
    ): ByteArray {
        checkZip(offset >= 0 && length in 1..MAX_ENTRY_BYTES + 131070 && offset <= size - length)
        if (Thread.currentThread().isInterrupted) throw InterruptedException()
        val end = offset + length - 1
        val call =
            http.newCall(
                request
                    .newBuilder()
                    .header("Accept-Encoding", "identity")
                    .header("Range", "bytes=$offset-$end")
                    .build(),
            )
        return call.execute().use { response ->
            if (response.code == 200 || response.code == 501) throw RangesUnavailable()
            if (response.code != 206) throw IOException("SA download request failed (${response.code}).")
            checkZip(response.header("Content-Range") == "bytes $offset-$end/$size")
            val body = response.body ?: throw IOException("SA download response is empty.")
            body.byteStream().readNBytes(length + 1).also { checkZip(it.size == length) }
        }
    }

    private fun buffer(bytes: ByteArray): ByteBuffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)

    private fun ByteBuffer.u16(offset: Int): Int = getShort(offset).toInt() and 65535

    private fun ByteBuffer.u32(offset: Int): Long = getInt(offset).toLong() and 0xffff_ffffL

    private fun checkZip(condition: Boolean) {
        if (!condition) throw IOException("The JDK archive or byte-range response is invalid.")
    }

    private companion object {
        const val MAX_DIRECTORY_BYTES: Int = 4 * 1024 * 1024
        const val MAX_ENTRY_BYTES: Int = 32 * 1024 * 1024
    }
}

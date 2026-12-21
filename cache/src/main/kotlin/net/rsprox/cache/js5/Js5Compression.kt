package net.rsprox.cache.js5

import io.netty.buffer.ByteBuf
import io.netty.buffer.ByteBufInputStream
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream
import org.tukaani.xz.LZMAInputStream
import java.io.SequenceInputStream
import java.util.zip.GZIPInputStream

internal object Js5Compression {
    private const val UNCOMPRESSED = 0
    private const val BZIP2 = 1
    private const val GZIP = 2
    private const val LZMA = 3
    private const val MAX_SIZE = 64 * 1024 * 1024
    private val bzip2Header = "BZh1".toByteArray()

    /** Reads one container, leaving any trailing disk version in the input. */
    fun uncompress(input: ByteBuf): ByteBuf {
        require(input.readableBytes() >= 5) { "Truncated JS5 container header" }
        val type = input.readUnsignedByte().toInt()
        val length = input.readInt()
        val extra = if (type == UNCOMPRESSED) 0 else 4
        require(length in 0..(input.readableBytes() - extra)) { "Invalid JS5 container length: $length" }
        if (type == UNCOMPRESSED) {
            return input.readRetainedSlice(length)
        }

        val size = input.readInt()
        require(size in 0..MAX_SIZE) { "Invalid decompressed JS5 length: $size" }
        val payload = input.readSlice(length)
        val stream =
            when (type) {
                BZIP2 -> {
                    val prefixed = SequenceInputStream(bzip2Header.inputStream(), ByteBufInputStream(payload))
                    BZip2CompressorInputStream(prefixed)
                }
                GZIP -> GZIPInputStream(ByteBufInputStream(payload))
                LZMA -> {
                    val properties = payload.readByte()
                    val dictionarySize = payload.readIntLE()
                    require(dictionarySize in 0..MAX_SIZE) { "Invalid LZMA dictionary size: $dictionarySize" }
                    LZMAInputStream(ByteBufInputStream(payload), size.toLong(), properties, dictionarySize)
                }
                else -> error("Unknown JS5 compression type: $type")
            }

        stream.use { decoded ->
            input.alloc().buffer(size, size).use { output ->
                while (output.isWritable) {
                    check(output.writeBytes(decoded, output.writableBytes()) > 0) { "Truncated JS5 data" }
                }
                check(decoded.read() == -1) { "Excess decompressed JS5 data" }
                return output.retain()
            }
        }
    }
}

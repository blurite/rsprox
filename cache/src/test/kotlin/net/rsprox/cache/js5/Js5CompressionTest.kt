package net.rsprox.cache.js5

import io.netty.buffer.Unpooled
import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class Js5CompressionTest {
    @Test
    fun `reads headerless bzip2, gzip and lzma without consuming the version trailer`() {
        val containers =
            listOf(
                "AQAAADwAAABoMUFZJlNZgyOmTAAAD5+AQAACAAAQCAAmAAwAIABQgyYgKqZMTTRIoWLFDBgkeGjBQ+LuSKcKEhBkdMmA",
                "AgAAACQAAABoH4sIAAAAAAAC//MKNlUoSS0uUUhJLEn0oh0HAFvSbmxoAAAA",
                // Raw LZMA with a known output size and no end marker.
                "AwAAABoAAABoXQAAgAAAJRTCoFtezX5ScNw5dC/QQ5YywAA=",
            )
        for (encoded in containers) {
            Unpooled.buffer().use { input ->
                input.writeBytes(Base64.getDecoder().decode(encoded)).writeShort(42)
                Js5Compression.uncompress(input).use { output ->
                    assertEquals("JS5 test data".repeat(8), output.toString(Charsets.UTF_8))
                }
                assertEquals(42, input.readUnsignedShort())
            }
        }
    }

    @Test
    fun `uncompressed data outlives the source buffer`() {
        val output =
            Unpooled.buffer().use { input ->
                input.writeByte(0).writeInt(4).writeInt(1234).writeShort(5)
                Js5Compression.uncompress(input)
            }
        output.use {
            assertEquals(4, it.readableBytes())
            assertEquals(1234, it.readInt())
        }
    }

    @Test
    fun `rejects truncated or oversized containers`() {
        Unpooled.buffer().use { input ->
            input.writeByte(0).writeInt(5).writeInt(123)
            assertFailsWith<IllegalArgumentException> { Js5Compression.uncompress(input) }
            input.clear().writeByte(2).writeInt(0).writeInt(Int.MAX_VALUE)
            assertFailsWith<IllegalArgumentException> { Js5Compression.uncompress(input) }
        }
    }
}

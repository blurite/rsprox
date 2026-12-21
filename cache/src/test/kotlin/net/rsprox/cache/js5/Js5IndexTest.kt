package net.rsprox.cache.js5

import io.netty.buffer.Unpooled
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class Js5IndexTest {
    @Test
    fun `reads smart IDs and all optional index fields in wire order`() {
        Unpooled.buffer().use { buffer ->
            buffer.writeByte(7).writeInt(123).writeByte(0xf).writeShort(2)
            buffer.writeShort(3).writeInt(Int.MIN_VALUE or 70000)
            buffer.writeZero(8) // Group names
            buffer.writeInt(90).writeInt(91)
            buffer.writeZero(8 + 128) // Uncompressed checksums and digests
            buffer.writeInt(50).writeInt(100).writeInt(51).writeInt(101)
            buffer.writeInt(42).writeInt(43)
            buffer.writeShort(1).writeShort(2)
            buffer.writeShort(4).writeShort(0).writeInt(Int.MIN_VALUE or 80000)
            buffer.writeZero(12) // File names

            val index = Js5Index.read(buffer)
            assertFalse(buffer.isReadable)
            assertEquals(123, index.version)
            assertEquals(listOf(3, 70003), index.map { it.id })
            assertNull(index[4])
            val group = assertNotNull(index[70003])
            assertEquals(43, group.version)
            assertEquals(91, group.checksum)
            assertEquals(51, group.length)

            // Two stripes, with lengths (2, 1) and (1, 2). The second length is delta-coded.
            buffer.clear().writeBytes("abXcYZ".toByteArray())
            buffer.writeInt(2).writeInt(-1).writeInt(1).writeInt(1).writeByte(2)
            val files = group.unpack(buffer)
            try {
                assertEquals("abc", files.getValue(0).toString(Charsets.UTF_8))
                assertEquals("XYZ", files.getValue(80000).toString(Charsets.UTF_8))
                assertFalse(buffer.isReadable)
            } finally {
                files.values.forEach { it.release() }
            }
        }
    }

    @Test
    fun `original and versioned indexes use unsigned short IDs`() {
        for (protocol in 5..6) {
            Unpooled.buffer().use { buffer ->
                buffer.writeByte(protocol)
                if (protocol == 6) buffer.writeInt(12)
                buffer.writeByte(0).writeShort(1).writeShort(40000)
                buffer.writeInt(123).writeInt(456).writeShort(1).writeShort(50000)
                val index = Js5Index.read(buffer)
                assertFalse(index.hasLengths)
                assertEquals(if (protocol == 6) 12 else 0, index.version)
                val group = assertNotNull(index[40000])
                val file = Unpooled.buffer().use { group.unpack(it.writeInt(789)).getValue(50000) }
                file.use { assertEquals(789, it.readInt()) }
            }
        }
    }

    @Test
    fun `rejects invalid file lengths before allocating output buffers`() {
        val group = Js5Group(1, 0, 0, 0, intArrayOf(1, 2))
        Unpooled.buffer().use { input ->
            input.writeInt(Int.MAX_VALUE).writeInt(0).writeByte(1)
            assertFailsWith<IllegalArgumentException> { group.unpack(input) }
        }
    }
}

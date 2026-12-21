package net.rsprox.cache.store

import net.rsprox.cache.Js5MasterIndex
import net.rsprox.cache.js5.use
import java.nio.ByteBuffer
import kotlin.test.Test
import kotlin.test.assertEquals

class OpenRs2GroupStoreTest {
    @Test
    fun `resolves version and checksum from the master index and reuses the archive index`() {
        val master = Js5MasterIndex(240, container(ByteBuffer.allocate(8).putInt(101).putInt(202)))
        val index =
            ByteBuffer.allocate(18)
                .put(5).put(0).putShort(1).putShort(9)
                .putInt(303).putInt(404).putShort(1).putShort(0)
        val requests = mutableListOf<List<Int>>()
        val store =
            OpenRs2GroupStore(
                master,
                readGroup = { archive, group, version, checksum ->
                    requests += listOf(archive, group, version, checksum)
                    if (archive == 255) container(index) else byteArrayOf(42)
                },
                includeVersionTrailer = true,
            )

        repeat(2) {
            store.get(0, 9).use { buffer ->
                assertEquals(42, buffer.readByte().toInt())
                assertEquals(404, buffer.readUnsignedShort())
            }
        }
        assertEquals(
            listOf(listOf(255, 0, 202, 101), listOf(0, 9, 404, 303), listOf(0, 9, 404, 303)),
            requests,
        )
    }

    private fun container(data: ByteBuffer): ByteArray =
        ByteBuffer.allocate(5 + data.capacity()).put(0).putInt(data.capacity()).put(data.array()).array()
}

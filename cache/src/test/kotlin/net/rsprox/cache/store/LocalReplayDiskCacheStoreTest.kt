package net.rsprox.cache.store

import net.rsprox.cache.Js5MasterIndex
import net.rsprox.cache.js5.use
import org.junit.jupiter.api.io.TempDir
import java.nio.ByteBuffer
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class LocalReplayDiskCacheStoreTest {
    @TempDir
    lateinit var cacheDirectory: Path

    @Test
    fun `opens disk cache and compares its master index`() {
        val expected = byteArrayOf(1, 2, 3, 4)
        writeIndex(255, 255, expected.size)
        val data = ByteBuffer.allocate(520 + 8 + expected.size)
        data.position(520).putShort(255).putShort(0).putInt(255).put(expected)
        Files.write(cacheDirectory.resolve("main_file_cache.dat2"), data.array())

        LocalReplayDiskCacheStore(cacheDirectory).use { store ->
            store.open()
            assertEquals(ReplayCacheMatch.MATCH, store.match(Js5MasterIndex(240, expected)))
            assertEquals(ReplayCacheMatch.MISMATCH, store.match(Js5MasterIndex(240, byteArrayOf(9))))
        }
    }

    @Test
    fun `reads chained extended sectors from the music file and strips the version`() {
        val group = 65536
        val expected = ByteArray(515) { it.toByte() }
        writeIndex(40, group, expected.size + 2)
        Files.createFile(cacheDirectory.resolve("main_file_cache.dat2"))
        val data = ByteBuffer.allocate(520 * 4)
        // The last four header bytes contain the next sector number and the archive ID.
        data.position(520).putInt(group).putShort(0).putInt((3 shl 8) or 40).put(expected, 0, 510)
        data.position(520 * 3).putInt(group).putShort(1).putInt(40).put(expected, 510, 5).putShort(123)
        Files.write(cacheDirectory.resolve("main_file_cache.dat2m"), data.array())

        LocalReplayDiskCacheStore(cacheDirectory).use { store ->
            assertNotNull(store.get(40, group)).use { buffer ->
                assertContentEquals(expected, ByteArray(buffer.readableBytes()).also { buffer.readBytes(it) })
            }
            assertNull(store.get(40, group - 1))
            assertNull(store.get(40, group + 1))
            assertNull(store.get(41, group))
        }
    }

    @Test
    fun `rejects a sector belonging to another group`() {
        writeIndex(2, 9, 4)
        val data = ByteBuffer.allocate(520 * 2)
        data.position(520).putShort(10).putShort(0).putInt(2).putInt(123)
        Files.write(cacheDirectory.resolve("main_file_cache.dat2"), data.array())
        LocalReplayDiskCacheStore(cacheDirectory).use { store ->
            assertNull(store.get(2, 9))
        }
    }

    @Test
    fun `rejects a directory with no cache`() {
        assertFailsWith<IllegalArgumentException> {
            LocalReplayDiskCacheStore(cacheDirectory).open()
        }
    }

    private fun writeIndex(archive: Int, group: Int, size: Int) {
        val index = ByteBuffer.allocate((group + 1) * 6)
        // Each entry contains a three-byte size and a three-byte first sector number.
        index.position(group * 6).put(0).putShort(size.toShort()).put(0).putShort(1)
        Files.write(cacheDirectory.resolve("main_file_cache.idx$archive"), index.array())
    }
}

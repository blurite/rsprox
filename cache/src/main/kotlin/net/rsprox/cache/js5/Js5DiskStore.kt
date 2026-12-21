package net.rsprox.cache.js5

import io.netty.buffer.ByteBuf
import io.netty.buffer.Unpooled
import java.io.EOFException
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.Path

/** Read-only disk cache. Callers serialize reads and close under the replay store lock. */
internal class Js5DiskStore(private val root: Path) : AutoCloseable {
    private val legacy = !Files.exists(root.resolve("main_file_cache.dat2"))
    private val indexes = arrayOfNulls<FileChannel>(256)
    private val sector = ByteBuffer.allocate(SECTOR_SIZE)
    private val data = FileChannel.open(root.resolve(if (legacy) "main_file_cache.dat" else "main_file_cache.dat2"))
    private val music = lazy {
        val path = root.resolve("main_file_cache.dat2m")
        if (Files.exists(path)) FileChannel.open(path) else data
    }

    /** Returns the JS5 container without the disk-only two-byte group version. */
    fun read(archive: Int, group: Int): ByteBuf? {
        require(archive in indexes.indices && group >= 0)
        val index = indexes[archive] ?: run {
            val path = root.resolve("main_file_cache.idx$archive")
            if (!Files.exists(path)) return null
            FileChannel.open(path).also { indexes[archive] = it }
        }
        val offset = group.toLong() * INDEX_ENTRY_SIZE
        if (offset + INDEX_ENTRY_SIZE > index.size()) return null
        readFully(index, offset, INDEX_ENTRY_SIZE)
        val size = sector.readMedium()
        var block = sector.readMedium()
        if (block == 0) return null

        val channel = if (archive == MUSIC_ARCHIVE) music.value else data
        val extended = group >= 65536
        val headerSize = if (extended) 10 else 8
        val bytes = ByteArray(size)
        var written = 0
        var part = 0
        do {
            check(block != 0) { "Premature end of sector chain for $archive:$group" }
            val length = minOf(SECTOR_SIZE - headerSize, size - written)
            readFully(channel, block.toLong() * SECTOR_SIZE, headerSize + length)
            val actualGroup = if (extended) sector.int else sector.short.toInt() and 0xffff
            val actualPart = sector.short.toInt() and 0xffff
            block = sector.readMedium()
            val actualArchive = sector.get().toInt() and 0xff
            val expectedArchive = if (legacy) (archive + 1) and 0xff else archive
            check(actualGroup == group && actualPart == part && actualArchive == expectedArchive) {
                "Invalid sector header for $archive:$group at part $part"
            }
            sector.get(bytes, written, length)
            written += length
            part++
        } while (written < size)

        val length = if (archive != ARCHIVESET && size >= 2) size - 2 else size
        return Unpooled.wrappedBuffer(bytes, 0, length)
    }

    private fun readFully(channel: FileChannel, offset: Long, length: Int) {
        sector.clear().limit(length)
        while (sector.hasRemaining()) {
            if (channel.read(sector, offset + sector.position()) < 0) throw EOFException("Truncated JS5 cache file")
        }
        sector.flip()
    }

    private fun ByteBuffer.readMedium(): Int = ((short.toInt() and 0xffff) shl 8) or (get().toInt() and 0xff)

    override fun close() {
        data.close()
        if (music.isInitialized() && music.value !== data) music.value.close()
        indexes.forEach { it?.close() }
    }

    companion object {
        const val ARCHIVESET = 255
        private const val MUSIC_ARCHIVE = 40
        private const val INDEX_ENTRY_SIZE = 6
        private const val SECTOR_SIZE = 520
    }
}

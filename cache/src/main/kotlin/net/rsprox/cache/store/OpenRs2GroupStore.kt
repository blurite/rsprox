package net.rsprox.cache.store

import io.netty.buffer.ByteBuf
import io.netty.buffer.Unpooled
import net.rsprox.cache.Js5MasterIndex
import net.rsprox.cache.dictionary.openrs2.CacheScope
import net.rsprox.cache.js5.Js5Compression
import net.rsprox.cache.js5.Js5Index
import net.rsprox.cache.js5.use
import net.rsprox.cache.util.downloadOpenRs2Group
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.CRC32

public class OpenRs2GroupStore internal constructor(
    private val masterIndex: Js5MasterIndex,
    private val readGroup: (Int, Int, Int, Int) -> ByteArray,
    private val includeVersionTrailer: Boolean = false,
) : GroupStore {
    @Suppress("UNUSED_PARAMETER")
    public constructor(id: Int, masterIndex: Js5MasterIndex) : this(masterIndex, ::download, true)

    private class Archive(val checksum: Int, val version: Int)

    private val archives: List<Archive> by lazy {
        Unpooled.wrappedBuffer(masterIndex.data).use { compressed ->
            Js5Compression.uncompress(compressed).use { buffer ->
                require(buffer.readableBytes() % 8 == 0) { "Invalid versioned JS5 master index" }
                List(buffer.readableBytes() / 8) { Archive(buffer.readInt(), buffer.readInt()) }
            }
        }
    }
    private val indexes = ConcurrentHashMap<Int, Js5Index>()

    override fun get(
        archive: Int,
        group: Int,
    ): ByteBuf {
        if (archive == MASTER_INDEX && group == MASTER_INDEX) {
            return Unpooled.wrappedBuffer(masterIndex.data)
        }
        val (version, checksum) = metadata(archive, group)
        val data = readGroup(archive, group, version, checksum)
        return if (includeVersionTrailer) {
            Unpooled.wrappedBuffer(data, byteArrayOf((version ushr 8).toByte(), version.toByte()))
        } else {
            Unpooled.wrappedBuffer(data)
        }
    }

    private fun metadata(
        archive: Int,
        group: Int,
    ): Pair<Int, Int> {
        return if (archive == MASTER_INDEX) {
            val entry = archives[group]
            entry.version to entry.checksum
        } else {
            val index = indexes.computeIfAbsent(archive) { loadIndex(it) }
            val entry =
                checkNotNull(index[group]) {
                    "OpenRS2 group metadata unavailable for $archive:$group"
                }
            entry.version to entry.checksum
        }
    }

    private fun loadIndex(archive: Int): Js5Index {
        check((archives.getOrNull(archive)?.checksum ?: 0) != 0) { "Unknown archive: $archive" }
        return get(MASTER_INDEX, archive).use { compressed ->
            Js5Compression.uncompress(compressed).use { uncompressed ->
                Js5Index.read(uncompressed)
            }
        }
    }

    internal companion object {
        private const val MASTER_INDEX: Int = 0xFF

        internal fun download(archive: Int, group: Int, version: Int, checksum: Int): ByteArray {
            val data = downloadOpenRs2Group(CacheScope.RuneScape, archive, group, version, checksum)
            check(CRC32().apply { update(data) }.value.toInt() == checksum) { "OpenRS2 group CRC mismatch for $archive:$group" }
            return data
        }
    }
}

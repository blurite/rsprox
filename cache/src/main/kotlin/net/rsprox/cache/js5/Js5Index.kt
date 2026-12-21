package net.rsprox.cache.js5

import io.netty.buffer.ByteBuf
import net.rsprot.buffer.extensions.gSmart2or4

internal class Js5Index private constructor(
    val version: Int,
    val hasLengths: Boolean,
    private val groups: Map<Int, Js5Group>,
) : Iterable<Js5Group> {
    val size: Int get() = groups.size

    operator fun get(id: Int): Js5Group? = groups[id]

    override fun iterator(): Iterator<Js5Group> = groups.values.iterator()

    companion object {
        private const val NAMES = 1
        private const val DIGESTS = 2
        private const val LENGTHS = 4
        private const val UNCOMPRESSED_CHECKSUMS = 8

        fun read(buffer: ByteBuf): Js5Index {
            val protocol = buffer.readUnsignedByte().toInt()
            require(protocol in 5..7) { "Unsupported JS5 index protocol: $protocol" }
            val version = if (protocol >= 6) buffer.readInt() else 0
            val flags = buffer.readUnsignedByte().toInt()
            val hasNames = flags and NAMES != 0
            val hasLengths = flags and LENGTHS != 0

            fun readNumber(): Int = if (protocol == 7) buffer.gSmart2or4() else buffer.readUnsignedShort()

            fun readIds(count: Int): IntArray {
                require(count <= buffer.readableBytes() / 2) { "Truncated JS5 ID table" }
                var id = 0
                return IntArray(count) { index ->
                    val delta = readNumber()
                    require(index == 0 || delta > 0) { "Duplicate JS5 ID: $id" }
                    id = Math.addExact(id, delta)
                    id
                }
            }

            // The index stores each field for all groups before moving to the next field.
            val count = readNumber()
            require(count <= buffer.readableBytes() / 12) { "Truncated JS5 group table" }
            val ids = readIds(count)
            if (hasNames) buffer.skipBytes(count * 4)
            val checksums = IntArray(count) { buffer.readInt() }
            if (flags and UNCOMPRESSED_CHECKSUMS != 0) buffer.skipBytes(count * 4)
            if (flags and DIGESTS != 0) buffer.skipBytes(Math.multiplyExact(count, 64))
            val lengths =
                if (hasLengths) {
                    IntArray(count) {
                        val length = buffer.readInt()
                        buffer.skipBytes(4) // Uncompressed length
                        length
                    }
                } else {
                    null
                }
            val versions = IntArray(count) { buffer.readInt() }
            val fileCounts = IntArray(count) { readNumber() }
            val groups = LinkedHashMap<Int, Js5Group>(count)
            for (i in ids.indices) {
                val files = readIds(fileCounts[i])
                groups[ids[i]] = Js5Group(ids[i], versions[i], checksums[i], lengths?.get(i) ?: 0, files)
            }
            if (hasNames) {
                for (files in fileCounts) buffer.skipBytes(Math.multiplyExact(files, 4))
            }
            return Js5Index(version, hasLengths, groups)
        }
    }
}

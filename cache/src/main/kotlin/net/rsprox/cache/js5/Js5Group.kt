package net.rsprox.cache.js5

import io.netty.buffer.ByteBuf

internal class Js5Group(
    val id: Int,
    val version: Int,
    val checksum: Int,
    val length: Int,
    private val fileIds: IntArray,
) {
    /** Each returned file owns one reference, including the single-file case. */
    fun unpack(input: ByteBuf): Map<Int, ByteBuf> {
        require(fileIds.isNotEmpty()) { "Empty JS5 group: $id" }
        if (fileIds.size == 1) return mapOf(fileIds[0] to input.retain())

        // Each stripe ends up split across the files. Its table stores signed length deltas.
        val stripes = input.getUnsignedByte(input.writerIndex() - 1).toInt()
        val tableSize = Math.multiplyExact(stripes * 4, fileIds.size)
        require(tableSize < input.readableBytes()) { "Truncated JS5 stripe table" }
        val dataSize = input.readableBytes() - tableSize - 1
        val table = input.slice(input.readerIndex() + dataSize, tableSize)
        val sizes = IntArray(fileIds.size)
        var remaining = dataSize
        repeat(stripes) {
            var length = 0
            for (i in fileIds.indices) {
                length = Math.addExact(length, table.readInt())
                require(length in 0..remaining) { "Invalid JS5 stripe length: $length" }
                remaining -= length
                sizes[i] += length
            }
        }
        require(remaining == 0) { "JS5 stripe lengths do not match group size" }

        val files = LinkedHashMap<Int, ByteBuf>(fileIds.size)
        try {
            for (i in fileIds.indices) {
                files[fileIds[i]] = input.alloc().buffer(sizes[i], sizes[i])
            }
            table.readerIndex(0)
            repeat(stripes) {
                var length = 0
                for (file in files.values) {
                    length += table.readInt()
                    file.writeBytes(input, length)
                }
            }
            input.skipBytes(tableSize + 1)
            return files
        } catch (error: Throwable) {
            files.values.forEach { it.release() }
            throw error
        }
    }
}

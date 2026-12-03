package net.rsprox.patch.osrs

import net.rsprox.patch.native.NativeEdit
import net.rsprox.patch.native.NativeExecutable
import net.rsprox.patch.native.NativeExecutable.Section
import net.rsprox.patch.native.matchesAt
import net.rsprox.patch.native.nativeBytePattern
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Arrays

internal object OsrsMacStartupPorts {
    fun edits(
        source: ByteArray,
        executable: NativeExecutable,
        port: ByteArray,
    ): List<NativeEdit> {
        val constants = checkNotNull(executable.constants)
        val code = executable.code
        val candidates = findTables(source, constants)
        if (candidates.isEmpty()) return emptyList()
        val table =
            checkNotNull(candidates.singleOrNull()) {
                "Expected one OSRS macOS startup port table in ${constants.name}, found ${candidates.size}"
            }
        val fixedPorts = constants.virtualAddress + (table - constants.start)
        val perWorldPorts = fixedPorts + 16
        val image = ByteBuffer.wrap(source).order(ByteOrder.LITTLE_ENDIAN)
        val branches = mutableListOf<Pair<Int, ByteArray>>()
        for (offset in code.start until code.end) {
            for (layout in layouts) {
                if (!layout.matches(source, code, offset)) continue
                if (ripTarget(image, code, offset + layout.fixedDisplacement) != fixedPorts) continue
                if (ripTarget(image, code, offset + layout.worldDisplacement) != perWorldPorts) continue
                branches += offset to layout.fixedBranch
            }
        }
        val (branch, branchBytes) =
            checkNotNull(branches.singleOrNull()) {
                "Expected one OSRS macOS startup selector referencing both port pairs, found ${branches.size}"
            }
        return listOf(
            NativeEdit("startup game port, macOS primary", constants, table, port),
            NativeEdit("startup game port, macOS fallback", constants, table + Int.SIZE_BYTES, port),
            NativeEdit("startup port branch, macOS", code, branch, branchBytes),
        )
    }

    private fun findTables(
        bytes: ByteArray,
        section: Section,
    ): List<Int> =
        buildList {
            for (offset in section.start..(section.end - originalTable.size)) {
                if (bytes[offset] != originalTable[0]) continue
                if (Arrays.equals(bytes, offset, offset + originalTable.size, originalTable, 0, originalTable.size)) {
                    add(offset)
                }
            }
        }

    private fun ripTarget(
        image: ByteBuffer,
        code: Section,
        displacement: Int,
    ): Long = code.virtualAddress + (displacement - code.start) + Int.SIZE_BYTES + image.getInt(displacement)

    private class Layout(
        pattern: String,
        val fixedDisplacement: Int,
        val worldDisplacement: Int,
        val fixedBranch: ByteArray,
    ) {
        private val bytes = nativeBytePattern(pattern)

        fun matches(
            image: ByteArray,
            section: Section,
            offset: Int,
        ): Boolean =
            image[offset] == bytes[0] &&
                offset <= section.end - bytes.size &&
                image.matchesAt(offset, bytes)
    }

    private val originalTable =
        ByteBuffer
            .allocate(32)
            .order(ByteOrder.LITTLE_ENDIAN)
            .putInt(43594)
            .putInt(443)
            .putLong(0)
            .putInt(40000)
            .putInt(50000)
            .putLong(0)
            .array()

    // Both branches store the loaded pair at the same destination. The RIP-relative references identify the table.
    private const val ADD_WORLD_PORTS = "66 0F 6E 83 ?? ?? ?? ?? 66 0F 70 C0 50 66 0F FE 05 ?? ?? ?? ??"
    private const val WRITE_PORTS = "66 0F D6 83 ?? ?? ?? ??"
    private val fallThrough = byteArrayOf(0x90.toByte(), 0x90.toByte())
    private val layouts =
        listOf(
            Layout("75 0A 66 0F 6F 05 ?? ?? ?? ?? EB 15 $ADD_WORLD_PORTS $WRITE_PORTS", 6, 29, fallThrough),
            Layout("75 0A F3 0F 7E 05 ?? ?? ?? ?? EB 15 $ADD_WORLD_PORTS $WRITE_PORTS", 6, 29, fallThrough),
            Layout(
                "74 17 $ADD_WORLD_PORTS EB 08 F3 0F 7E 05 ?? ?? ?? ?? $WRITE_PORTS",
                29,
                19,
                byteArrayOf(0xEB.toByte(), 0x17),
            ),
        )
}

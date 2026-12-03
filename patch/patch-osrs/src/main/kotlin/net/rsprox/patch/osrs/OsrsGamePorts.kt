package net.rsprox.patch.osrs

import net.rsprox.patch.native.NativeEdit
import net.rsprox.patch.native.NativeExecutable
import net.rsprox.patch.native.NativeExecutable.Section
import net.rsprox.patch.native.littleEndianInt
import net.rsprox.patch.native.matchesAt
import net.rsprox.patch.native.nativeBytePattern
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal object OsrsGamePorts {
    fun edits(
        source: ByteArray,
        executable: NativeExecutable,
        port: Int,
    ): List<NativeEdit> {
        val section = executable.code
        val constants = findPortConstants(source, section)
        val replacement = littleEndianInt(port)
        return when (executable.platform) {
            OsrsPlatform.WINDOWS -> windowsEdits(source, section, constants, replacement)
            OsrsPlatform.MACOS ->
                macEdits(source, section, constants, replacement) +
                    OsrsMacStartupPorts.edits(source, executable, replacement).ifEmpty {
                        macLegacyStartupEdits(source, section, constants, replacement)
                    }
        }
    }

    private fun windowsEdits(
        source: ByteArray,
        section: Section,
        constants: List<Int>,
        replacement: ByteArray,
    ): List<NativeEdit> {
        return listOf(windowsFirst, windowsSecond).flatMapIndexed { index, layouts ->
            val matches =
                layouts.flatMap { layout ->
                    constants.filter { layout.site.matches(source, section, it) }.map { layout to it }
                }
            val path = index + 1
            val (layout, primary) =
                checkNotNull(matches.singleOrNull()) {
                    "Expected one OSRS Windows port block for selection path $path, found ${matches.size}"
                }
            layout.edits(section, path, primary, replacement)
        }
    }

    private fun macEdits(
        source: ByteArray,
        section: Section,
        constants: List<Int>,
        replacement: ByteArray,
    ): List<NativeEdit> {
        val matches =
            macLayouts.flatMap { layout ->
                constants.filter { layout.site.matches(source, section, it) }.map { primary ->
                    layout to primary
                }
            }
        val (layout, primary) =
            checkNotNull(matches.singleOrNull()) {
                "Expected one OSRS macOS primary and fallback port block in ${section.name}, found ${matches.size}"
            }
        val image = ByteBuffer.wrap(source).order(ByteOrder.LITTLE_ENDIAN)
        val fallback = primary + layout.fallbackOffset
        val primaryField = image.getInt(primary + layout.primaryFieldOffset)
        val fallbackField = image.getInt(fallback + layout.fallbackFieldOffset)
        check(fallbackField.toLong() == primaryField.toLong() + 4) {
            "OSRS macOS port selection block does not store to adjacent fields"
        }
        // The conditional moves would replace these values with the per-world ports in local mode.
        return listOf(
            NativeEdit("primary game port", section, primary, replacement),
            NativeEdit("primary per-world port override", section, primary + 4, nops),
            NativeEdit("fallback game port", section, fallback, replacement),
            NativeEdit("fallback per-world port override", section, fallback + 4, nops),
        )
    }

    private fun macLegacyStartupEdits(
        source: ByteArray,
        section: Section,
        constants: List<Int>,
        replacement: ByteArray,
    ): List<NativeEdit> {
        val matches =
            macStartupLayouts.flatMap { layout ->
                constants.filter { layout.site.matches(source, section, it) }.map { layout to it }
            }
        val (layout, primary) =
            checkNotNull(matches.singleOrNull()) {
                "Expected one OSRS macOS startup port block, found ${matches.size}"
            }
        return listOf(
            NativeEdit("startup game port, macOS primary", section, primary, replacement),
            NativeEdit("startup game port, macOS fallback", section, primary + layout.fallbackOffset, replacement),
            NativeEdit("startup port branch, macOS", section, primary - layout.branchOffset, shortNops),
        )
    }

    private fun findPortConstants(
        source: ByteArray,
        section: Section,
    ): List<Int> {
        val matches = mutableListOf<Int>()
        for (offset in section.start..(section.end - originalPort.size)) {
            if (source[offset] != originalPort[0]) continue
            if (originalPort.indices.all { source[offset + it] == originalPort[it] }) matches += offset
        }
        return matches
    }

    private class PortSite(
        before: String,
        after: String,
    ) {
        private val prefix = nativeBytePattern(before)
        private val suffix = nativeBytePattern(after)

        fun matches(
            bytes: ByteArray,
            section: Section,
            offset: Int,
        ): Boolean {
            val start = offset - prefix.size
            val after = offset + originalPort.size
            return start >= section.start &&
                after <= section.end - suffix.size &&
                bytes.matchesAt(start, prefix) &&
                bytes.matchesAt(after, suffix)
        }
    }

    private class MacLayout(
        compare: String,
        addWorld: String = "41 03 16",
        primaryStore: String = "89 B3",
        fallbackStore: String = "89 83",
    ) {
        val site =
            PortSite(
                "BA 40 9C 00 00 $addWorld $compare BE",
                "0F 45 F2 $primaryStore ?? ?? ?? ?? BA 50 C3 00 00 $addWorld $compare B8 BB 01 00 00 0F 45 C2 $fallbackStore ?? ?? ?? ??",
            )
        val primaryFieldOffset = 7 + nativeBytePattern(primaryStore).size
        val fallbackFieldOffset = 7 + nativeBytePattern(fallbackStore).size
        val fallbackOffset =
            primaryFieldOffset + 10 + nativeBytePattern(addWorld).size + nativeBytePattern(compare).size
    }

    private class WindowsLayout(
        beforePrimary: String,
        beforeFallback: String,
        afterFallback: String,
        private val fallbackBranchOffset: Int = 0,
    ) {
        val site = PortSite(beforePrimary, "$beforeFallback BB 01 00 00 $afterFallback")
        private val branchOffset = beforePrimary.split(" ").size
        private val fallbackOffset = Int.SIZE_BYTES + beforeFallback.split(" ").size

        fun edits(
            section: Section,
            path: Int,
            primary: Int,
            replacement: ByteArray,
        ): List<NativeEdit> =
            buildList {
                val fallback = primary + fallbackOffset
                add(NativeEdit("primary game port, Windows path $path", section, primary, replacement))
                add(NativeEdit("fallback game port, Windows path $path", section, fallback, replacement))
                add(NativeEdit("primary port branch, Windows path $path", section, primary - branchOffset, shortNops))
                if (fallbackBranchOffset != 0) {
                    add(
                        NativeEdit(
                            "fallback port branch, Windows path $path",
                            section,
                            fallback - fallbackBranchOffset,
                            shortNops,
                        ),
                    )
                }
            }
    }

    private val originalPort = littleEndianInt(43594)
    private val shortNops = ByteArray(2) { 0x90.toByte() }
    private val nops = ByteArray(3) { 0x90.toByte() }
    private val windowsFirst =
        listOf(
            WindowsLayout(
                "75 07 B8",
                "EB 0C 41 8B 86 ?? ?? ?? ?? 05 40 9C 00 00 41 89 86 ?? ?? ?? ?? 3B 0D ?? ?? ?? ?? 75 07 B8",
                "EB 0C 41 8B 86 ?? ?? ?? ?? 05 50 C3 00 00",
                fallbackBranchOffset = 3,
            ),
            WindowsLayout(
                "75 0A C7 44 24 34",
                "EB 17 48 8B 84 24 ?? ?? ?? ?? 8B 80 ?? ?? ?? ?? 05 40 9C 00 00 89 44 24 34 48 8B 84 24 ?? ?? ?? ?? 8B 4C 24 34 89 88 ?? ?? ?? ?? 48 8B 84 24 ?? ?? ?? ?? 48 8B 0D ?? ?? ?? ?? 8B 49 08 39 88 ?? ?? ?? ?? 75 0A C7 44 24 38",
                "EB 17 48 8B 84 24 ?? ?? ?? ?? 8B 80 ?? ?? ?? ?? 05 50 C3 00 00",
                fallbackBranchOffset = 6,
            ),
            WindowsLayout(
                "75 07 B9",
                "EB 0C 8B 89 ?? ?? ?? ?? 81 C1 40 9C 00 00 89 8E ?? ?? ?? ?? 3B 15 ?? ?? ?? ?? 75 07 B8",
                "EB 0B 8B 86 ?? ?? ?? ?? 05 50 C3 00 00",
                fallbackBranchOffset = 3,
            ),
            WindowsLayout(
                "75 07 B9",
                "EB 0C 8B 89 ?? ?? ?? ?? 81 C1 40 9C 00 00 89 8F ?? ?? ?? ?? 3B 15 ?? ?? ?? ?? 75 07 B8",
                "EB 0B 8B 87 ?? ?? ?? ?? 05 50 C3 00 00",
                fallbackBranchOffset = 3,
            ),
            WindowsLayout(
                "75 07 B8",
                "EB 0B 8B 81 ?? ?? ?? ?? 05 40 9C 00 00 89 81 ?? ?? ?? ?? 3B 15 ?? ?? ?? ?? 75 07 B8",
                "EB 0B 8B 81 ?? ?? ?? ?? 05 50 C3 00 00",
                fallbackBranchOffset = 3,
            ),
            WindowsLayout(
                "75 11 C7 81 ?? ?? ?? ??",
                "B8",
                "EB 1C 8B 81 ?? ?? ?? ?? 05 40 9C 00 00 89 81 ?? ?? ?? ?? 8B 81 ?? ?? ?? ?? 05 50 C3 00 00",
            ),
        )
    private val windowsSecond =
        listOf(
            WindowsLayout(
                "75 0A C7 44 24 24",
                "EB 10 48 8B 44 24 70 8B 00 05 40 9C 00 00 89 44 24 24 48 8B 44 24 30 8B 4C 24 24 89 88 ?? ?? ?? ?? 48 8B 44 24 30 48 8B 0D ?? ?? ?? ?? 8B 49 08 39 88 ?? ?? ?? ?? 75 0A C7 44 24 28",
                "EB 10 48 8B 44 24 70 8B 00 05 50 C3 00 00",
                fallbackBranchOffset = 6,
            ),
            WindowsLayout(
                "75 07 B8",
                "EB 07 8B 07 05 40 9C 00 00 89 83 ?? ?? ?? ?? 3B 0D ?? ?? ?? ?? 75 07 B9",
                "EB 08 8B 0F 81 C1 50 C3 00 00",
                fallbackBranchOffset = 3,
            ),
            WindowsLayout(
                "75 12 B8",
                "B9",
                "89 83 ?? ?? ?? ?? EB 15 8B 06 05 40 9C 00 00 89 83 ?? ?? ?? ?? 8B 0E 81 C1 50 C3 00 00",
            ),
        )
    private val macLayouts =
        listOf(
            MacLayout("39 C8"),
            MacLayout("48 39 C8"),
            MacLayout("39 C8", "41 03 16", "41 89 B4 24", "41 89 84 24"),
            MacLayout("39 C8", "03 17", "41 89 B4 24", "41 89 84 24"),
        )

    private class MacStartupLayout(
        before: String,
        after: String,
        val fallbackOffset: Int,
    ) {
        val site = PortSite(before, after)
        val branchOffset = nativeBytePattern(before).size
    }

    private val macStartupLayouts =
        listOf(
            MacStartupLayout(
                "75 0C B8 BB 01 00 00 B9",
                "EB 12 41 8B ?? ?? ?? ?? ?? 8D 88 40 9C 00 00 05 50 C3 00 00 41 89 ?? ?? ?? ?? ?? 41 89",
                fallbackOffset = -5,
            ),
            MacStartupLayout(
                "75 13 41 C7 84 24 ?? ?? ?? ??",
                "B8 BB 01 00 00 EB 1B 41 8B 84 24 ?? ?? ?? ?? 8D 88 40 9C 00 00 41 89 8C 24 ?? ?? ?? ?? 05 50 C3 00 00",
                fallbackOffset = 5,
            ),
        )
}

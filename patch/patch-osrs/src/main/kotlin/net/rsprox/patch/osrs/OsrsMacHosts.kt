package net.rsprox.patch.osrs

import net.rsprox.patch.native.NativeEdit
import net.rsprox.patch.native.NativeExecutable
import net.rsprox.patch.native.NativeExecutable.Section
import net.rsprox.patch.native.NativePatchPlan
import net.rsprox.patch.native.matchesAt
import net.rsprox.patch.native.nativeBytePattern
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal object OsrsMacHosts {
    fun patch(
        source: ByteArray,
        plan: NativePatchPlan,
        customHostDomain: String?,
    ) {
        val image = ByteBuffer.wrap(source).order(ByteOrder.LITTLE_ENDIAN)
        val executable = plan.executable
        val modernEdits = modernEdits(source, image, executable)
        if (modernEdits.isNotEmpty()) {
            plan.add(modernEdits)
            if (customHostDomain != null) {
                plan.replaceString("custom host domain", listOf("runescape.com"), customHostDomain)
            }
            return
        }
        val legacyEdit = legacyEdit(source, image, executable.code)
        if (legacyEdit == null) {
            plan.warn("This macOS client has no recognized unrestricted-host edit")
        } else {
            plan.add(listOf(legacyEdit))
        }
        if (customHostDomain != null) plan.warn("This macOS client has no recognized custom host domain")
    }

    private fun modernEdits(
        source: ByteArray,
        image: ByteBuffer,
        executable: NativeExecutable,
    ): List<NativeEdit> {
        val code = executable.code
        val strings = executable.strings
        val gameHosts =
            (code.start..code.end - macGameHostCheck.size).mapNotNull { offset ->
                if (!source.matchesAt(offset, macGameHostCheck)) return@mapNotNull null
                val address = code.virtualAddress + (offset - code.start) + 7 + image.getInt(offset + 3)
                val stringOffset = strings.start + (address - strings.virtualAddress)
                if (stringOffset !in strings.start.toLong()..(strings.end - loopback.size).toLong() ||
                    !source.matchesAt(stringOffset.toInt(), loopback)
                ) {
                    return@mapNotNull null
                }
                val compare = offset + 19L + image.getInt(offset + 15)
                if (compare !in code.start.toLong() until code.end.toLong()) return@mapNotNull null
                offset to stringOffset.toInt()
            }
        val (gameHost, sentinel) = gameHosts.singleOrNull() ?: return emptyList()
        val codebaseHost =
            (code.start..code.end - macCodebaseHostCheck.size).singleOrNull { offset ->
                if (!source.matchesAt(offset, macCodebaseHostCheck)) return@singleOrNull false
                val allowed = offset + 31L + image.getInt(offset + 27)
                val denied = offset + 38L + image.getInt(offset + 34)
                allowed == denied && allowed in code.start.toLong() until code.end.toLong()
            } ?: return emptyList()
        return listOf(
            NativeEdit("custom host sentinel", strings, sentinel, byteArrayOf(0)),
            NativeEdit(
                "custom game host",
                code,
                gameHost + macGameHostCheck.size - 4,
                byteArrayOf(0x41, 0xB7.toByte(), 1, 0x90.toByte()),
            ),
            NativeEdit("custom codebase host", code, codebaseHost + 31, byteArrayOf(0xB3.toByte(), 1)),
        )
    }

    private fun legacyEdit(
        source: ByteArray,
        image: ByteBuffer,
        code: Section,
    ): NativeEdit? {
        val offset =
            (code.start..code.end - macHostBlock.size).singleOrNull { offset ->
                if (!source.matchesAt(offset, macHostBlock)) return@singleOrNull false
                val first = offset + 8L + image.getInt(offset + 4)
                val second = offset + 23L + image.getInt(offset + 19)
                first == second && first in code.start.toLong() until code.end.toLong()
            } ?: return null
        return NativeEdit("custom hosts", code, offset + 3, byteArrayOf(0x84.toByte()))
    }

    private val loopback = nativeBytePattern("31 32 37 2E 30 2E 30 2E 31 00")
    private val macHostBlock =
        nativeBytePattern("84 C0 0F 85 ?? ?? ?? ?? E9 ?? ?? ?? ?? 4C 3B ?? ?? 0F 84 ?? ?? ?? ?? 49")
    private val macGameHostCheck =
        nativeBytePattern(
            "48 8D 35 ?? ?? ?? ?? 48 8B BD ?? ?? FF FF E8 ?? ?? ?? ?? 85 C0 75 12 " +
                "48 8B 83 ?? ?? 00 00 48 3B 05 ?? ?? ?? ?? 41 0F 94 C7",
        )
    private val macCodebaseHostCheck =
        nativeBytePattern(
            "48 8B 45 C0 48 8B 4D C8 48 01 C1 48 39 CA 74 ?? 48 29 C2 48 83 FA FF " +
                "0F 95 C3 E9 ?? ?? ?? ?? 31 DB E9 ?? ?? ?? ??",
        )
}

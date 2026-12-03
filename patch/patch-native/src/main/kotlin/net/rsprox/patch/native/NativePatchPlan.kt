package net.rsprox.patch.native

import net.rsprox.patch.native.NativeExecutable.Section
import java.nio.ByteBuffer
import java.nio.ByteOrder

public enum class NativePlatform {
    WINDOWS,
    MACOS,
}

public enum class NativeHostPolicy {
    ORIGINAL,
    LOOPBACK,
    ANY,
}

public data class NativeVarpCount(
    public val original: Int,
    public val replacement: Int,
) {
    init {
        require(original > 0 && replacement > 0) { "Varp counts must be positive" }
    }
}

public data class NativePatchChange(
    public val name: String,
    public val section: String,
    public val offset: Int,
    public val length: Int,
)

public class NativePatchedClient internal constructor(
    public val bytes: ByteArray,
    public val platform: NativePlatform,
    public val originalRsaModulus: String?,
    public val changes: List<NativePatchChange>,
    public val warnings: List<String>,
)

public class NativeEdit(
    private val name: String,
    private val section: Section,
    public val offset: Int,
    private val replacement: ByteArray,
) {
    init {
        check(replacement.isNotEmpty() && offset in section.start..(section.end - replacement.size)) {
            "The $name edit exceeds ${section.name}"
        }
    }

    internal val end: Int get() = offset + replacement.size

    internal fun apply(bytes: ByteArray): NativePatchChange {
        replacement.copyInto(bytes, offset)
        return NativePatchChange(name, section.name, offset, replacement.size)
    }
}

public class NativePatchPlan(
    private val source: ByteArray,
) {
    public val executable: NativeExecutable = NativeExecutable.read(source)
    private val edits = mutableListOf<NativeEdit>()
    private val warnings = mutableListOf<String>()
    private var originalRsaModulus: String? = null

    public fun add(edits: List<NativeEdit>) {
        this.edits += edits
    }

    public fun warn(message: String) {
        warnings += message
    }

    public fun replaceString(
        name: String,
        originals: List<String>,
        replacement: String,
        clearTail: Boolean = false,
    ) {
        val section = executable.strings
        val matches =
            originals.flatMap {
                value ->
                findStrings(source, section, value).map { offset -> offset to value }
            }
        val (offset, original) =
            checkNotNull(matches.singleOrNull()) {
                "Expected one $name string in ${section.name}, found ${matches.size}"
            }
        require(replacement.length <= original.length && replacement.all { it in ' '..'~' }) {
            "$name must fit in a ${original.length}-byte ASCII string"
        }
        val length = if (clearTail) original.length else replacement.length
        edits += NativeEdit(name, section, offset, replacement.encodeToByteArray().copyOf(length + 1))
    }

    public fun replaceRsa(
        replacement: String,
        slotLength: Int,
        searchRadius: Int,
    ) {
        require(replacement.length in 1..slotLength && replacement.all(::isHexDigit)) {
            "Expected an RSA modulus of at most $slotLength hexadecimal digits"
        }
        val section = executable.strings
        val candidates = mutableSetOf<Int>()
        for (exponent in findStrings(source, section, "10001")) {
            val searchStart = maxOf(section.start, exponent - searchRadius)
            val searchEnd = minOf(section.end, exponent + searchRadius)
            for (start in searchStart..(searchEnd - slotLength - 1)) {
                if (start > section.start && source[start - 1] != 0.toByte()) continue
                val end = start + slotLength
                if (source[end] != 0.toByte()) continue
                if ((start until end).all { isHexDigit(source[it].toInt().toChar()) }) candidates += start
            }
        }
        val offset =
            checkNotNull(candidates.singleOrNull()) {
                "Expected one $slotLength-digit RSA modulus near exponent 10001 in ${section.name}, found ${candidates.size}"
            }
        originalRsaModulus = source.decodeToString(offset, offset + slotLength)
        edits += NativeEdit("RSA modulus", section, offset, replacement.encodeToByteArray().copyOf(slotLength))
    }

    public fun customize(
        varpCount: NativeVarpCount?,
        siteDomain: String?,
        clientName: String?,
    ) {
        if (varpCount != null && varpCount.original != varpCount.replacement) {
            val varpEdits = NativeCustomizations.varpEdits(source, executable, varpCount)
            if (varpEdits.isEmpty()) warn("No recognized varp-count instructions for ${varpCount.original}")
            add(varpEdits)
        }
        add(
            NativeBranding.edits(
                source,
                executable,
                siteDomain,
                clientName,
                edits,
                warnings,
            ),
        )
    }

    public fun finish(): NativePatchedClient {
        val sorted = edits.sortedBy { it.offset }
        check(sorted.zipWithNext().all { (left, right) -> left.end <= right.offset }) {
            "Overlapping native patch sites"
        }
        val output = source.copyOf()
        val changes = sorted.map { it.apply(output) }
        return NativePatchedClient(output, executable.platform, originalRsaModulus, changes, warnings.toList())
    }

    private fun findStrings(
        bytes: ByteArray,
        section: Section,
        value: String,
    ): List<Int> {
        val needle = value.encodeToByteArray()
        val matches = mutableListOf<Int>()
        for (offset in section.start until section.end - needle.size) {
            if (bytes[offset] != needle[0]) continue
            if (offset > section.start && bytes[offset - 1] != 0.toByte()) continue
            if (bytes[offset + needle.size] != 0.toByte()) continue
            if (needle.indices.all { bytes[offset + it] == needle[it] }) matches += offset
        }
        return matches
    }
}

public fun nativeBytePattern(pattern: String): List<Byte?> =
    pattern.split(' ').map { if (it == "??") null else it.toInt(16).toByte() }

public fun ByteArray.matchesAt(
    offset: Int,
    pattern: List<Byte?>,
): Boolean = pattern.indices.all { pattern[it] == null || pattern[it] == this[offset + it] }

public fun littleEndianInt(value: Int): ByteArray =
    ByteBuffer
        .allocate(Int.SIZE_BYTES)
        .order(ByteOrder.LITTLE_ENDIAN)
        .putInt(value)
        .array()

private fun isHexDigit(char: Char): Boolean = char in '0'..'9' || char in 'a'..'f' || char in 'A'..'F'

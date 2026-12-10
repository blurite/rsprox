package net.rsprox.protocol.rs3.buffer

import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.crypto.cipher.StreamCipher

/** Reads a NUL-terminated CP1252 string, optionally preceded by a zero version byte. */
public fun JagByteBuf.gStringCp1252(versioned: Boolean = false): String {
    if (versioned) {
        require(g1() == 0) { "Expected a zero native string version marker" }
    }
    return buildString {
        while (true) {
            val byte = g1()
            if (byte == 0) break
            appendCp1252(byte)
        }
    }
}

public fun JagByteBuf.gHuffmanString(codec: HuffmanCodec?): String {
    // Limit bit reads to the current payload.
    val input = buffer.slice(buffer.readerIndex(), buffer.readableBytes())
    val result = checkNotNull(codec) { "RS3 Huffman codec is not initialized" }.decode(input)
    buffer.readerIndex(buffer.readerIndex() + input.readerIndex())
    // RSProt uses U+FFFD for bytes omitted by the RS3 CP1252 conversion.
    return result.filter { it != '\uFFFD' }
}

public fun JagByteBuf.gIsaacString(
    cipher: StreamCipher,
    limit: Long,
): String {
    return buildString {
        var count = 0L
        while (count++ < limit) {
            val byte = (g1() - cipher.nextInt()) and 0xFF
            if (byte == 0) break
            appendCp1252(byte)
        }
    }
}

private fun StringBuilder.appendCp1252(byte: Int) {
    val character = if (byte in 0x80..0x9F) CP1252_EXTENSION[byte - 0x80] else byte.toChar()
    if (character != '\u0000') {
        append(character)
    }
}

private const val CP1252_EXTENSION =
    "\u20ac\u0000\u201a\u0192\u201e\u2026\u2020\u2021\u02c6\u2030\u0160\u2039\u0152\u0000\u017d\u0000" +
        "\u0000\u2018\u2019\u201c\u201d\u2022\u2013\u2014\u02dc\u2122\u0161\u203a\u0153\u0000\u017e\u0178"

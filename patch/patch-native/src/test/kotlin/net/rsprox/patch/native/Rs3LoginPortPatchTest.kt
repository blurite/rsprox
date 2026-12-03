package net.rsprox.patch.native

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith

@OptIn(ExperimentalStdlibApi::class)
internal class Rs3LoginPortPatchTest {
    @Test
    fun `patches only the six port operands in executable code`() {
        val original = fixture()
        original.copyInto(original, 0x370, 0x220, 0x23C) // Code alignment padding
        original.copyInto(original, 0x420, 0x220, 0x23C) // Data section
        val expected = original.copyOf()
        val image = littleEndian(expected)
        for ((primary, alternate) in listOf(0x22B to 0x231, 0x26A to 0x26F, 0x2AB to 0x2B1)) {
            image.putInt(primary, 34000)
            image.putInt(alternate, 34001)
        }

        assertContentEquals(expected, patch(original).bytes)
    }

    @Test
    fun `rejects missing duplicate and inconsistent sites without changing the file`() {
        assertRejected(fixture().also { it[0x260] = 0 }, "no match for world selection")
        val duplicate = fixture()
        duplicate.copyInto(duplicate, 0x2E0, 0x220, 0x23C)
        assertRejected(duplicate, "multiple matches for later lobby selection")
        val inconsistent = fixture()
        littleEndian(inconsistent).putInt(0x2A3, 0x23460)
        assertRejected(inconsistent, "different mode offsets")
    }

    @Test
    fun `rejects a code section that extends beyond the file`() {
        val original = fixture()
        littleEndian(original).putInt(0x198 + 16, Int.MAX_VALUE)
        assertRejected(original, "Invalid x64 PE header or section bounds")
    }

    private fun assertRejected(
        original: ByteArray,
        message: String,
    ) {
        val snapshot = original.copyOf()
        assertContains(assertFailsWith<IllegalStateException> { patch(original) }.message.orEmpty(), message)
        assertContentEquals(snapshot, original)
    }

    private fun patch(bytes: ByteArray): NativePatchedClient =
        Rs3Patcher.patch(bytes, Rs3PatchOptions(loginPorts = Rs3LoginPorts(34000, 34001)))

    private fun fixture(): ByteArray {
        val bytes = ByteArray(0x600)
        val image = littleEndian(bytes)
        image.putShort(0, 0x5A4D)
        image.putInt(0x3C, 0x80)
        image.putInt(0x80, 0x4550)
        image.putShort(0x84, 0x8664.toShort())
        image.putShort(0x86, 2)
        image.putShort(0x94, 0x100)
        image.putShort(0x98, 0x20B)
        ".text".encodeToByteArray().copyInto(bytes, 0x198)
        ".rdata".encodeToByteArray().copyInto(bytes, 0x1C0)
        image.putInt(0x198 + 8, 0x160)
        image.putInt(0x198 + 16, 0x200)
        image.putInt(0x198 + 20, 0x200)
        image.putInt(0x198 + 36, 0x60000020)
        image.putInt(0x1C0 + 8, 0x200)
        image.putInt(0x1C0 + 16, 0x200)
        image.putInt(0x1C0 + 20, 0x400)
        image.putInt(0x1C0 + 36, 0x40000040)
        // All three compares use the same displacement, which is absent from the old revision table.
        "48398650340200750E41BE4AAA000041BCBB010000EB1AB8C0630000".hexToByteArray().copyInto(bytes, 0x220)
        "49398050340200750CBF4AAA0000BEBB010000EB18B8C0630000".hexToByteArray().copyInto(bytes, 0x260)
        "48398250340200750E41BE4AAA000041BFBB010000EB1BB8C0630000".hexToByteArray().copyInto(bytes, 0x2A0)
        return bytes
    }

    private fun littleEndian(bytes: ByteArray): ByteBuffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
}

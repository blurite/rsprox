package net.rsprox.patch.osrs

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

@OptIn(ExperimentalStdlibApi::class)
internal class OsrsPatcherTest {
    @Test
    fun `unapproved branding leaves duplicate stock text alone while applying varp and host edits`() {
        val source = windowsClient()
        val stock = OsrsPatcher.patch(source, OsrsPatchOptions())
        assertContentEquals(source, stock.bytes)
        assertEquals(emptyList(), stock.changes)
        assertEquals(null, stock.originalRsaModulus)

        val greeting = "Welcome to Old School RuneScape"
        val site = "https://support.runescape.com/hc/en-gb"
        greeting.encodeToByteArray().copyInto(source, 0x720)
        site.encodeToByteArray().copyInto(source, 0x740)
        greeting.encodeToByteArray().copyInto(source, 0x790)
        "BA88130000E800000000".hexToByteArray().copyInto(source, 0x3B0)
        "4533C0BA88130000E800000000".hexToByteArray().copyInto(source, 0x400)
        val result =
            OsrsPatcher.patch(
                source,
                OsrsPatchOptions(
                    hostPolicy = OsrsHostPolicy.ANY,
                    varpCount = OsrsVarpCount(5000, 15000),
                    siteDomain = "rsprox.net",
                    clientName = "RSProx",
                ),
            )
        assertOnlyReportedChanges(source, result)
        assertEquals(0, result.bytes[0x5A0].toInt())
        assertContentEquals(source.copyOfRange(0x720, 0x7B0), result.bytes.copyOfRange(0x720, 0x7B0))
        assertTrue(result.changes.none { it.name == "client branding" })
        assertTrue(result.warnings.single().contains("no approved branding sites"))
        assertEquals(5000, image(result.bytes).getInt(0x3B1))
        assertEquals(15000, image(result.bytes).getInt(0x404))
        assertEquals(1, result.changes.count { it.name == "varp count" })
    }

    @Test
    fun `rewrites both Windows selection sites and leaves other port literals intact`() {
        val source = windowsClient()
        val original = source.copyOf()
        val result = OsrsPatcher.patch(source, options)
        assertEquals(OsrsPlatform.WINDOWS, result.platform)
        assertEquals("a".repeat(256), result.originalRsaModulus)
        val portOffsets = listOf(0x323, 0x344, 0x367, 0x36C)
        assertEquals(portOffsets, result.changes.filter { it.name.contains("game port") }.map { it.offset })
        for (port in portOffsets) assertEquals(34000, image(result.bytes).getInt(port))
        for (branch in listOf(0x320, 0x341, 0x364)) {
            assertContentEquals("9090".hexToByteArray(), result.bytes.copyOfRange(branch, branch + 2))
        }
        assertEquals(43594, image(result.bytes).getInt(0x3D0))
        assertEquals(43594, image(result.bytes).getInt(0x780))
        assertContentEquals(original, source)
        assertOnlyReportedChanges(original, result)
    }

    @Test
    fun `rewrites both macOS port modes for either compare width`() {
        for (compare in listOf("39C8", "4839C8")) {
            val source = macClient(compare)
            val result = OsrsPatcher.patch(source, options)
            assertEquals(OsrsPlatform.MACOS, result.platform)
            assertEquals(43594, image(result.bytes).getInt(0x3E0))
            val ports = result.changes.filter { it.name.endsWith("game port") }
            assertEquals(2, ports.size)
            for (port in ports) {
                assertEquals(34000, image(result.bytes).getInt(port.offset))
                assertContentEquals(
                    "909090".hexToByteArray(),
                    result.bytes.copyOfRange(port.offset + 4, port.offset + 7),
                )
            }
            assertEquals(34000, image(result.bytes).getInt(0x820))
            assertEquals(34000, image(result.bytes).getInt(0x824))
            assertEquals(40000, image(result.bytes).getInt(0x830))
            assertEquals(50000, image(result.bytes).getInt(0x834))
            val branch = if (compare == "39C8") "9090" else "EB17"
            assertContentEquals(branch.hexToByteArray(), result.bytes.copyOfRange(0x380, 0x382))
            assertOnlyReportedChanges(source, result)
        }
    }

    @Test
    fun `rejects duplicate instructions and a truncated section without changing the source`() {
        val duplicate = windowsClient()
        duplicate.copyInto(duplicate, 0x400, 0x320, 0x355)
        val original = duplicate.copyOf()
        assertFailsWith<IllegalStateException> { OsrsPatcher.patch(duplicate, options) }
        assertContentEquals(original, duplicate)

        assertFailsWith<IllegalStateException> { OsrsPatcher.patch(windowsClient().copyOf(0x740), options) }

        val badStore = macClient("39C8")
        val fallbackStore = 0x320 + 11 + 24 + 9
        image(badStore).putInt(fallbackStore, 0x1234)
        assertFailsWith<IllegalStateException> { OsrsPatcher.patch(badStore, options) }

        val badTableReference = macClient("39C8")
        image(badTableReference).putInt(0x386, 0)
        assertFailsWith<IllegalStateException> { OsrsPatcher.patch(badTableReference, options) }
    }

    @Test
    fun `checks the byte length of replacement URLs`() {
        assertFailsWith<IllegalArgumentException> {
            OsrsPatcher.patch(windowsClient(), options.copy(javConfigUrl = "https://example.test/" + "x".repeat(60)))
        }
        assertFailsWith<IllegalArgumentException> {
            OsrsPatcher.patch(windowsClient(), options.copy(javConfigUrl = "https://example.test/ñ"))
        }
    }

    @Test
    @OptIn(ExperimentalPathApi::class)
    fun `stages a separate macOS app with its executable and resources`() {
        val directory = Files.createTempDirectory("osrs-app-test-")
        try {
            val source = directory.resolve("Original.app")
            val executable = Files.createDirectories(source.resolve("Contents/MacOS")).resolve("osclient")
            val stock = macClient("4839C8")
            Files.write(executable, stock)
            val resource = Files.createDirectories(source.resolve("Contents/Resources")).resolve("sample.txt")
            Files.writeString(resource, "sample")
            val plist = source.resolve("Contents/Info.plist")
            val originalPlist = "<plist><dict><key>CFBundleExecutable</key><string></string></dict></plist>"
            Files.writeString(plist, originalPlist)
            val output = directory.resolve("Patched.app")
            val patched = OsrsMacApplication.stage(source, output, options)
            assertContentEquals(patched.bytes, Files.readAllBytes(output.resolve("Contents/MacOS/osclient")))
            assertEquals("sample", Files.readString(output.resolve("Contents/Resources/sample.txt")))
            assertTrue(Files.readString(output.resolve("Contents/Info.plist")).contains("<string>osclient</string>"))
            assertContentEquals(stock, Files.readAllBytes(executable))
            assertEquals(originalPlist, Files.readString(plist))
            assertFailsWith<IllegalArgumentException> { OsrsMacApplication.stage(source, output, options) }
        } finally {
            directory.deleteRecursively()
        }
    }

    private fun windowsClient(): ByteArray {
        val bytes = ByteArray(0x800)
        val pe = image(bytes)
        pe.putShort(0, 0x5A4D)
        pe.putInt(0x3C, 0x80)
        pe.putInt(0x80, 0x4550)
        pe.putShort(0x84, 0x8664.toShort())
        pe.putShort(0x86, 2)
        pe.putShort(0x94, 0x100)
        pe.putShort(0x98, 0x20B)
        sectionPe(bytes, 0x198, ".text", 0x300, 0x200, 0x60000020)
        sectionPe(bytes, 0x1C0, ".rdata", 0x500, 0x300, 0x40000040)
        val first =
            "7507B94AAA0000EB0C8B89A400070081C1409C0000898F583100003B1551B7E0007507B8" +
                "BB010000EB0B8B871C3200000550C30000"
        val second =
            "7512B84AAA0000B9BB010000898338320000EB158B0605409C0000898338320000" +
                "8B0E81C150C30000"
        first.hexToByteArray().copyInto(bytes, 0x320)
        second.hexToByteArray().copyInto(bytes, 0x364)
        pe.putInt(0x3D0, 43594)
        pe.putInt(0x780, 43594)
        writeStrings(bytes)
        return bytes
    }

    private fun macClient(compare: String): ByteArray {
        val bytes = ByteArray(0x900)
        val macho = image(bytes)
        macho.putInt(0, 0xFEEDFACF.toInt())
        macho.putInt(4, 0x01000007)
        macho.putInt(12, 2)
        macho.putInt(16, 1)
        macho.putInt(20, 312)
        macho.putInt(32, 0x19)
        macho.putInt(36, 312)
        "__TEXT".encodeToByteArray().copyInto(bytes, 40)
        macho.putLong(32 + 48, bytes.size.toLong())
        macho.putInt(32 + 64, 3)
        sectionMachO(bytes, 104, "__text", 0x300, 0x200)
        sectionMachO(bytes, 184, "__cstring", 0x500, 0x300)
        sectionMachO(bytes, 264, "__const", 0x800, 0x100)
        val block =
            "BA409C0000410316${compare}BE4AAA00000F45F289B320310000" +
                "BA50C30000410316${compare}B8BB0100000F45C2898324310000"
        block.hexToByteArray().copyInto(bytes, 0x320)
        val worldPorts = "660F6E83CC310000660F70C050660FFE0500000000"
        val store = "660FD68308310000"
        val early = compare == "39C8"
        val startup =
            if (early) {
                "750A660F6F0500000000EB15$worldPorts$store"
            } else {
                "7417${worldPorts}EB08F30F7E0500000000$store"
            }
        startup.hexToByteArray().copyInto(bytes, 0x380)
        val fixedDisplacement = 0x380 + if (early) 6 else 29
        val worldDisplacement = 0x380 + if (early) 29 else 19
        macho.putInt(fixedDisplacement, 0x820 - fixedDisplacement - 4)
        macho.putInt(worldDisplacement, 0x830 - worldDisplacement - 4)
        macho
            .putInt(0x820, 43594)
            .putInt(0x824, 443)
            .putInt(0x830, 40000)
            .putInt(0x834, 50000)
        macho.putInt(0x3E0, 43594)
        writeStrings(bytes)
        return bytes
    }

    private fun sectionPe(
        bytes: ByteArray,
        record: Int,
        name: String,
        offset: Int,
        length: Int,
        flags: Int,
    ) {
        name.encodeToByteArray().copyInto(bytes, record)
        image(bytes)
            .putInt(record + 8, length)
            .putInt(record + 16, length)
            .putInt(record + 20, offset)
            .putInt(record + 36, flags)
    }

    private fun sectionMachO(
        bytes: ByteArray,
        record: Int,
        name: String,
        offset: Int,
        length: Int,
    ) {
        name.encodeToByteArray().copyInto(bytes, record)
        "__TEXT".encodeToByteArray().copyInto(bytes, record + 16)
        image(
            bytes,
        ).putLong(record + 32, 0x100000000 + offset).putLong(record + 40, length.toLong()).putInt(record + 48, offset)
    }

    private fun writeStrings(bytes: ByteArray) {
        "https://oldschool.config.runescape.com/jav_config.ws?m=0".encodeToByteArray().copyInto(bytes, 0x510)
        "http://www.runescape.com/g=oldscape/slr.ws?order=LPWM".encodeToByteArray().copyInto(bytes, 0x560)
        "127.0.0.1".encodeToByteArray().copyInto(bytes, 0x5A0)
        "a".repeat(256).encodeToByteArray().copyInto(bytes, 0x600)
        "10001".encodeToByteArray().copyInto(bytes, 0x709)
    }

    private fun image(bytes: ByteArray): ByteBuffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
}

internal val options =
    OsrsPatchOptions(
        "http://127.0.0.1:8000/javconfig.ws",
        "http://127.0.0.1:8000/worldlist.ws",
        "c".repeat(256),
        34000,
        OsrsHostPolicy.LOOPBACK,
    )

internal fun assertOnlyReportedChanges(
    original: ByteArray,
    patched: OsrsPatchedClient,
) {
    assertEquals(original.size, patched.bytes.size)
    var unchangedStart = 0
    for (change in patched.changes) {
        assertEquals(
            -1,
            java.util.Arrays.mismatch(
                original,
                unchangedStart,
                change.offset,
                patched.bytes,
                unchangedStart,
                change.offset,
            ),
        )
        unchangedStart = change.offset + change.length
    }
    assertEquals(
        -1,
        java.util.Arrays.mismatch(
            original,
            unchangedStart,
            original.size,
            patched.bytes,
            unchangedStart,
            patched.bytes.size,
        ),
    )
}

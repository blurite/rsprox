package net.rsprox.patch.osrs

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalStdlibApi::class)
internal class OsrsFixtureTest {
    @Test
    fun `branding only changes the reviewed 243 1 slots for the original executables`() {
        val fixtures = pinnedOsrsFixtures().filter { it.revision == "243.1" }
        assertEquals(2, fixtures.size)
        for (fixture in fixtures) {
            val source = fixture.readExecutable()
            val unbranded = OsrsPatcher.patch(source, options)
            val branding = options.copy(clientName = "Blurite", siteDomain = "blurite.io")
            val branded = OsrsPatcher.patch(source, branding)
            val windows = fixture.platform == OsrsPlatform.WINDOWS
            val greetingOffset = if (windows) 0xC12580 else 0x10F0CD1
            val supportOffset = if (windows) 0xBAC2C8 else 0x10EC890
            val greeting = "Welcome to Blurite".padEnd(31, if (windows) '\u0000' else ' ')
            val supportLink = "https://support.blurite.io/hc/en-gb".padEnd(38, '\u0000')
            val expected = unbranded.bytes.copyOf()
            greeting.encodeToByteArray().copyInto(expected, greetingOffset)
            supportLink.encodeToByteArray().copyInto(expected, supportOffset)
            assertContentEquals(expected, branded.bytes, fixture.toString())
            assertEquals(
                setOf(greetingOffset, supportOffset),
                branded.changes
                    .filter { it.name == "client branding" }
                    .map { it.offset }
                    .toSet(),
            )
            assertEquals(unbranded.warnings, branded.warnings)

            val modified = source.copyOf(source.size + 1)
            val refused = OsrsPatcher.patch(modified, branding)
            assertContentEquals(unbranded.bytes.copyOf(modified.size), refused.bytes)
            assertTrue(refused.warnings.any { "no approved branding sites" in it })

            val oversized =
                OsrsPatcher.patch(
                    source,
                    branding.copy(
                        clientName = "é".repeat(12),
                        siteDomain =
                            "a".repeat(30) + ".test",
                    ),
                )
            assertContentEquals(unbranded.bytes, oversized.bytes)
            assertEquals(2, oversized.warnings.count { "replacement did not fit" in it })
        }
    }

    @Test
    fun `recognizes the current macOS custom host checks`() {
        val fixture = pinnedOsrsFixtures().single { it.platform == OsrsPlatform.MACOS && it.revision == "243.1" }
        val source = fixture.readExecutable()
        val result =
            OsrsPatcher.patch(
                source,
                OsrsPatchOptions(hostPolicy = OsrsHostPolicy.ANY, customHostDomain = "rsprox.net"),
            )
        assertOnlyReportedChanges(source, result)
        assertEquals(emptyList(), result.warnings)
        val changes = result.changes.filter { it.name.startsWith("custom ") }.associateBy { it.name }
        assertEquals(4, changes.size)
        assertBytes("00", result, changes.getValue("custom host sentinel"))
        assertBytes("41b70190", result, changes.getValue("custom game host"))
        assertBytes("b301", result, changes.getValue("custom codebase host"))
        val domain = changes.getValue("custom host domain")
        assertEquals("rsprox.net\u0000", result.bytes.decodeToString(domain.offset, domain.offset + domain.length))
    }

    @Test
    fun `changes the Windows infrastructure domain only through the custom host option`() {
        val fixture = pinnedOsrsFixtures().single { it.platform == OsrsPlatform.WINDOWS && it.revision == "243.1" }
        val source = fixture.readExecutable()
        val customHosts = OsrsPatchOptions(hostPolicy = OsrsHostPolicy.ANY)
        val domainOffset = 0xBABBD8
        val originalSlot = "runescape.com\u0000"
        val branded = OsrsPatcher.patch(source, customHosts.copy(siteDomain = "blurite.io"))
        assertEquals(originalSlot, branded.bytes.decodeToString(domainOffset, domainOffset + originalSlot.length))

        val routed =
            OsrsPatcher.patch(
                source,
                customHosts.copy(siteDomain = "blurite.io", customHostDomain = "blurite.io"),
            )
        val expected = branded.bytes.copyOf()
        "blurite.io".padEnd(originalSlot.length, '\u0000').encodeToByteArray().copyInto(expected, domainOffset)
        assertContentEquals(expected, routed.bytes)
        val domain = routed.changes.single { it.name == "custom host domain" }
        assertEquals(domainOffset, domain.offset)
    }

    @Test
    fun `patches the pinned revisions for live and replay settings`() {
        val problems = mutableListOf<String>()
        for (fixture in pinnedOsrsFixtures()) {
            try {
                val source = fixture.readExecutable()
                verify(source, fixture, options)
                verify(
                    source,
                    fixture,
                    options.copy(worldListUrl = "http://127.0.0.1:8000/worldlist-replay.ws", gamePort = 34321),
                )
            } catch (failure: Exception) {
                problems += "$fixture: ${failure.message}"
            } catch (failure: AssertionError) {
                problems += "$fixture: ${failure.message}"
            }
        }
        assertEquals(emptyList(), problems, problems.joinToString("\n"))
    }

    @Test
    fun `preserves historical host and varp customizations when branding is unapproved`() {
        val fixtures = pinnedOsrsFixtures().filter { it.revision == "213.2.0" || it.revision == "223.1" }
        assertEquals(4, fixtures.size)
        for (fixture in fixtures) {
            val source = fixture.readExecutable()
            val originalVarps = if (fixture.wireRevision <= 216) 4000 else 5000
            val result =
                OsrsPatcher.patch(
                    source,
                    OsrsPatchOptions(
                        hostPolicy = OsrsHostPolicy.ANY,
                        varpCount = OsrsVarpCount(originalVarps, 15000),
                        siteDomain = "rsprox.net",
                        clientName = "RSProx",
                    ),
                )
            assertOnlyReportedChanges(source, result)
            assertEquals(null, result.originalRsaModulus)
            val varpEdits = result.changes.filter { it.name == "varp count" }
            val expectedCount = if (fixture.platform == OsrsPlatform.WINDOWS && originalVarps == 4000) 6 else 2
            assertEquals(expectedCount, varpEdits.size, fixture.toString())
            val original = ByteBuffer.wrap(source).order(ByteOrder.LITTLE_ENDIAN)
            val patched = ByteBuffer.wrap(result.bytes).order(ByteOrder.LITTLE_ENDIAN)
            for (edit in varpEdits) {
                assertEquals(originalVarps, original.getInt(edit.offset))
                assertEquals(15000, patched.getInt(edit.offset))
            }
            assertTrue(result.changes.none { it.name == "client branding" })
            assertTrue(result.warnings.any { "no approved branding sites" in it })
            val hosts = result.changes.filter { it.name == "custom hosts" }
            if (fixture.platform == OsrsPlatform.MACOS && fixture.wireRevision == 213) {
                assertEquals(0, hosts.size)
                assertTrue(result.warnings.any { "unrestricted-host" in it })
            } else {
                val site = hosts.single()
                assertEquals(
                    if (fixture.platform ==
                        OsrsPlatform.WINDOWS
                    ) {
                        0
                    } else {
                        0x84
                    },
                    result.bytes[site.offset].toInt() and 0xFF,
                )
            }
        }
    }

    private fun verify(
        source: ByteArray,
        fixture: OsrsFixture,
        options: OsrsPatchOptions,
    ) {
        val result = OsrsPatcher.patch(source, options)
        assertEquals(fixture.platform, result.platform)
        assertOnlyReportedChanges(source, result)
        val oldModulus = checkNotNull(result.originalRsaModulus).encodeToByteArray()
        assertEquals(fixture.rsaSha256, sha256(oldModulus))
        val rsa = result.changes.single { it.name == "RSA modulus" }
        assertContentEquals(
            checkNotNull(options.rsaModulus).encodeToByteArray().copyOf(rsa.length),
            result.bytes.copyOfRange(rsa.offset, rsa.offset + rsa.length),
        )
        val ports = result.changes.filter { it.name.contains("game port") }
        val originalImage = ByteBuffer.wrap(source).order(ByteOrder.LITTLE_ENDIAN)
        val image = ByteBuffer.wrap(result.bytes).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(4, ports.size)
        for (port in ports) {
            assertEquals(if ("fallback" in port.name) 443 else 43594, originalImage.getInt(port.offset))
            assertEquals(options.gamePort, image.getInt(port.offset))
        }
        for ((name, value) in listOf("javconfig" to options.javConfigUrl, "world list" to options.worldListUrl)) {
            val edit = result.changes.single { it.name == name }
            assertEquals(value + '\u0000', result.bytes.decodeToString(edit.offset, edit.offset + edit.length))
        }
        if (result.platform == OsrsPlatform.WINDOWS) {
            assertEquals(4, ports.count { it.section == ".text" })
            assertEquals(2, ports.count { it.name.startsWith("primary") })
            assertEquals(2, ports.count { it.name.startsWith("fallback") })
            val branches = result.changes.filter { it.name.contains("port branch") }
            assertEquals(2, branches.count { it.name.startsWith("primary") })
            for (edit in branches) {
                assertEquals(0x75, source[edit.offset].toInt() and 0xFF)
                assertBytes("9090", result, edit)
            }
        } else {
            val usesPortTable = fixture.wireRevision >= 221
            assertEquals(if (usesPortTable) 2 else 0, ports.count { it.section == "__const" })
            assertEquals(if (usesPortTable) 2 else 4, ports.count { it.section == "__text" })
            val branch = result.changes.single { it.name.startsWith("startup port branch") }
            val expected =
                when (source.decodeHex(branch.offset, branch.offset + 2)) {
                    "750a", "750c", "7513" -> "9090"
                    "7417" -> "eb17"
                    else -> error("Unrecognized original Mac startup branch")
                }
            assertBytes(expected, result, branch)
            if (usesPortTable) {
                val table = ports.first { it.section == "__const" }.offset
                assertEquals(40000, image.getInt(table + 16))
                assertEquals(50000, image.getInt(table + 20))
            }
            val overrides = result.changes.filter { it.name.endsWith("per-world port override") }
            assertEquals(2, overrides.size)
            for (edit in overrides) {
                assertBytes("909090", result, edit)
            }
        }
    }

    private fun assertBytes(
        expected: String,
        result: OsrsPatchedClient,
        edit: OsrsPatchChange,
    ) {
        assertEquals(expected, result.bytes.decodeHex(edit.offset, edit.offset + edit.length), edit.name)
    }

    private fun ByteArray.decodeHex(
        start: Int,
        end: Int,
    ): String = copyOfRange(start, end).toHexString()
}

package net.rsprox.patch.native

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.util.Arrays
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalStdlibApi::class)
internal class Rs3FixtureTest {
    @Test
    fun `plans the exact live and replay edits for archived RS3 builds`() {
        val directory = Path.of(checkNotNull(System.getProperty("rsprox.rs3.fixtureDirectory")))
        val manifest = checkNotNull(javaClass.getResourceAsStream("/rs3-fixtures.csv"))
        val rows = manifest.bufferedReader().useLines { it.drop(1).toList() }
        val problems = mutableListOf<String>()
        for (row in rows) {
            val (revision, environment, renderer, sha, rsaSha) = row.split(',')
            val label = "$revision $environment renderer $renderer (${sha.take(12)})"
            try {
                val stock = Files.readAllBytes(directory.resolve(sha).resolve("rs2client.exe"))
                assertEquals(sha, digest(stock))
                verify(stock, rsaSha, Rs3LoginPorts(34123, 34124))
                verify(stock, rsaSha, Rs3LoginPorts(48123, 48124))
                println("PASS $label")
            } catch (failure: Exception) {
                problems += "$label: ${failure.message}"
            } catch (failure: AssertionError) {
                problems += "$label: ${failure.message}"
            }
        }
        assertTrue(rows.isNotEmpty())
        assertEquals(emptyList(), problems, problems.joinToString("\n"))
    }

    private fun verify(
        stock: ByteArray,
        rsaSha: String,
        ports: Rs3LoginPorts,
    ) {
        val modulus = "c1".repeat(128)
        val result =
            Rs3Patcher.patch(
                stock,
                Rs3PatchOptions(rsaModulus = modulus, loginPorts = ports, windowTitle = true),
            )
        val before = ByteBuffer.wrap(stock).order(ByteOrder.LITTLE_ENDIAN)
        val after = ByteBuffer.wrap(result.bytes).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(rsaSha, digest(checkNotNull(result.originalRsaModulus).encodeToByteArray()))
        assertEquals(8, result.changes.size)
        var end = 0
        for (edit in result.changes) {
            assertTrue(Arrays.equals(stock, end, edit.offset, result.bytes, end, edit.offset))
            end = edit.offset + edit.length
            when {
                edit.name.endsWith(" primary port") -> {
                    assertEquals(43594, before.getInt(edit.offset))
                    assertEquals(ports.primary, after.getInt(edit.offset))
                }
                edit.name.endsWith(" alternate port") -> {
                    assertEquals(443, before.getInt(edit.offset))
                    assertEquals(ports.alternate, after.getInt(edit.offset))
                }
                edit.name == "RSA modulus" -> assertEquals(modulus, result.bytes.decodeToString(edit.offset, end))
                edit.name == "window title" ->
                    assertEquals(
                        "RuneScape\u0000",
                        result.bytes.decodeToString(edit.offset, end),
                    )
                else -> error("Unexpected RS3 edit ${edit.name}")
            }
        }
        assertTrue(Arrays.equals(stock, end, stock.size, result.bytes, end, result.bytes.size))
    }

    private fun digest(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(bytes).toHexString()
}

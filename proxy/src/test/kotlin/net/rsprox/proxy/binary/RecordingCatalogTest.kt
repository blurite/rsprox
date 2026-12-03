package net.rsprox.proxy.binary

import com.fasterxml.jackson.databind.node.ObjectNode
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import io.netty.buffer.ByteBufAllocator
import net.rsprot.protocol.ClientProt
import net.rsprox.protocol.v243.game.incoming.decoder.prot.GameClientProt
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.proxy.huffman.HuffmanProvider
import net.rsprox.proxy.rs3.binary.Rs3RecordingEncoding
import net.rsprox.proxy.rs3.binary.Rs3RecordingProt
import net.rsprox.proxy.worlds.WorldFlag
import java.io.OutputStream
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.FileTime
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.io.path.createTempDirectory
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import net.rsprox.protocol.rs3v950.game.outgoing.decoder.prot.GameServerProt as Rs3ServerProt

class RecordingCatalogTest {
    @BeforeTest
    fun loadHuffman() {
        HuffmanProvider.load()
    }

    @Test
    fun `only framed server tick end packets count across refill boundaries`() =
        withLibrary { root, _ ->
            val path = root.resolve("osrs.bin")
            val header = header().copy(js5MasterIndex = ByteArray(5000))
            val zone = GameServerProt.UPDATE_ZONE_PARTIAL_ENCLOSED_V2
            val payload = ByteArray(65535) { GameServerProt.SERVER_TICK_END.opcode.toByte() }
            write(path, header) { output ->
                output.write(packet(GameClientProt.WINDOW_STATUS, false, ByteArray(5), 10_000))
                repeat(25) {
                    output.write(packet(zone, true, payload))
                    output.write(packet(GameServerProt.SERVER_TICK_END, true, delta = 2_500))
                }
            }

            assertEquals(header, readBinaryHeader(path))
            assertEquals(RecordingScanner.Result(header.timestamp, 25, null), RecordingScanner().scan(path))
        }

    @Test
    fun `RS3 playback metadata counts game ticks and uses the captured lobby name`() =
        withLibrary { root, _ ->
            val path = root.resolve("rs3.incomplete.bin")
            val header = header(revision = 950).copy(clientName = "RS3 Native (Vulkan)")
            val gameStart = header.timestamp + 12_000
            val name = "Recorded Player".toByteArray()
            val lobby = ByteArray(50 + name.size + 16)
            name.copyInto(lobby, 49)
            val game = ByteArray(25).apply { this[8] = header.localPlayerIndex.toByte() }
            val transfer =
                Rs3RecordingEncoding.bytes {
                    it.writeByte(Rs3RecordingEncoding.VERSION)
                    it.writeShort(header.worldId)
                    it.writeShort(43594)
                    it.writeShort(0)
                    it.writeShort(header.localPlayerIndex)
                    it.writeLong(gameStart)
                    it.writeLong(12_000)
                    it.writeBoolean(true)
                    it.writeShort(1)
                    it.writeInt(1)
                }
            val tick = packet(Rs3ServerProt.SERVER_TICK_END, true, delta = 1_000)
            write(path, header) { output ->
                output.write(Rs3RecordingEncoding.initialization(false, 0, lobby))
                output.write(tick)
                output.write(tick)
                output.write(Rs3RecordingEncoding.initialization(true, 0, game))
                output.write(Rs3RecordingEncoding.initialization(true, 1, byteArrayOf(1)))
                output.write(packet(Rs3RecordingProt.LOBBY_TRANSFER, true, transfer, 10_000))
                output.write(tick)
            }

            assertEquals(RecordingScanner.Result(gameStart, 1, "Recorded Player"), RecordingScanner().scan(path))
        }

    @Test
    fun `catalog persists sorted rows and reconciles updated deleted and unsupported captures`() =
        withLibrary { root, index ->
            val old = root.resolve("nested/old.bin")
            val recent = root.resolve("recent.bin")
            val unsupported = root.resolve("unsupported.bin")
            val malformed = root.resolve("malformed.bin")
            val tick = packet(GameServerProt.SERVER_TICK_END, true)
            write(old, header(startedAt = 100)) { it.write(tick) }
            write(recent, header(startedAt = 200)) { it.write(tick) }
            write(unsupported, header(revision = 1, startedAt = 150)) {}
            Files.write(malformed, byteArrayOf(1, 2))
            Files.write(root.resolve("active.bin.part"), byteArrayOf(1))

            RecordingCatalog(root, index).use { catalog ->
                catalog.refresh()
                val entries = catalog.snapshot.entries
                assertNull(catalog.snapshot.issue)
                assertEquals(listOf(recent, unsupported, old, malformed), entries.map(catalog::pathFor))
                assertEquals(1L, entries.first().serverTicks)
                assertEquals("House Party", entries.first().header?.worldActivity)
                assertEquals(RecordingWorldMembership.FREE_TO_PLAY, entries.first().header?.membership)
                assertNull(entries[1].serverTicks)
                assertNotNull(entries[1].issue)
                assertNull(entries.last().header)
                assertTrue(Files.isRegularFile(index))
            }

            val saved = Files.readString(index)
            RecordingCatalog(root, index).use { catalog ->
                catalog.refresh()
                assertEquals(saved, Files.readString(index))
                Files.delete(old)
                write(recent, header(startedAt = 200)) {
                    it.write(tick)
                    it.write(tick)
                }
                catalog.refresh()
                val entries = catalog.snapshot.entries
                assertEquals(listOf(recent, unsupported, malformed), entries.map(catalog::pathFor))
                assertEquals(2L, entries.first().serverTicks)
                assertTrue(saved != Files.readString(index))
            }
        }

    @Test
    fun `live OSRS snapshots stay browsable while their packet scan waits for logout`() =
        withLibrary { root, index ->
            val path = root.resolve("live.bin")
            val tick = packet(GameServerProt.SERVER_TICK_END, true)
            write(path, header()) { it.write(tick) }
            var activePaths = setOf(path)

            RecordingCatalog(root, index) { activePaths }.use { catalog ->
                catalog.refresh()
                assertEquals(path, catalog.pathFor(catalog.snapshot.entries.single()))
                assertNotNull(
                    catalog.snapshot.entries
                        .single()
                        .header,
                )
                assertNull(
                    catalog.snapshot.entries
                        .single()
                        .serverTicks,
                )
                assertEquals(activePaths, catalog.snapshot.activePaths)

                activePaths = emptySet()
                catalog.refresh()
                assertEquals(
                    1L,
                    catalog.snapshot.entries
                        .single()
                        .serverTicks,
                )
            }
        }

    @Test
    fun `world membership backfills prior index rows without rescanning their packets`() =
        withLibrary { root, index ->
            val path = root.resolve("members.bin")
            val captureHeader =
                header(revision = 950).copy(
                    clientName = "RS3 Native",
                    worldFlags = WorldFlag.MEMBERS.bitflag,
                )
            write(path, captureHeader) {}
            val unknownPath = root.resolve("missing-world-list.bin")
            write(unknownPath, captureHeader.copy(worldFlags = 0, worldActivity = "")) {}
            val indexedHeader = RecordingHeader(200, 330, "House Party", "example.invalid", 950, 1, true)
            val indexed =
                RecordingEntry(path.fileName.toString(), Files.size(path), 1_000, indexedHeader, 15, "Recorded Player")
            val mapper = jacksonObjectMapper()
            val oldEntry = mapper.valueToTree<ObjectNode>(indexed)
            (oldEntry["header"] as ObjectNode).remove("membership")
            mapper.writeValue(index.toFile(), mapOf("version" to 1, "entries" to listOf(oldEntry)))

            RecordingCatalog(root, index).use { catalog ->
                catalog.refresh()
                val entries = catalog.snapshot.entries.associateBy { catalog.pathFor(it) }
                val members = entries.getValue(path)
                assertEquals(
                    indexed.copy(header = indexedHeader.copy(membership = RecordingWorldMembership.MEMBERS)),
                    members,
                )
                assertEquals(RecordingWorldMembership.UNKNOWN, entries.getValue(unknownPath).header?.membership)
            }
        }

    @Test
    fun `files and completed headers become browsable while other header reads are blocked`() =
        withLibrary { root, index ->
            val older = root.resolve("older.bin")
            val newest = root.resolve("newest.bin")
            write(older, header(startedAt = 100)) {}
            write(newest, header(startedAt = 200)) {}
            Files.setLastModifiedTime(newest, FileTime.fromMillis(2_000))

            val readingNewest = CountDownLatch(1)
            val readingOlder = CountDownLatch(1)
            val allowNewest = CountDownLatch(1)
            val allowOlder = CountDownLatch(1)
            val loadHeader: (Path) -> BinaryHeader = { path ->
                if (path == newest) {
                    readingNewest.countDown()
                    check(allowNewest.await(10, TimeUnit.SECONDS))
                } else {
                    readingOlder.countDown()
                    check(allowOlder.await(10, TimeUnit.SECONDS))
                }
                readBinaryHeader(path)
            }

            RecordingCatalog(root, index, loadHeader = loadHeader).use { catalog ->
                val scan = thread(isDaemon = true) { catalog.refresh() }
                try {
                    assertTrue(readingNewest.await(10, TimeUnit.SECONDS))
                    val discovered = catalog.snapshot.entries
                    assertEquals(listOf(newest, older), discovered.map(catalog::pathFor))
                    assertTrue(discovered.all { it.header == null })

                    allowNewest.countDown()
                    assertTrue(readingOlder.await(10, TimeUnit.SECONDS))
                    assertEquals(listOf(200L, null), catalog.snapshot.entries.map { it.header?.startedAt })
                } finally {
                    allowNewest.countDown()
                    allowOlder.countDown()
                    scan.join(10_000)
                }

                assertEquals(listOf(200L, 100L), catalog.snapshot.entries.map { it.header?.startedAt })
                assertEquals(listOf(0L, 0L), catalog.snapshot.entries.map { it.serverTicks })
            }
        }

    private fun header(
        revision: Int = 243,
        startedAt: Long = 1_765_000_000_000,
    ): BinaryHeader =
        BinaryHeader(
            headerVersion = BinaryHeader.HEADER_VERSION,
            revision = revision,
            subRevision = 1,
            clientType = 1,
            platformType = 1,
            timestamp = startedAt,
            worldId = 330,
            worldFlags = 0,
            worldLocation = 0,
            worldHost = "world330.runescape.com",
            worldActivity = "House Party",
            localPlayerIndex = 42,
            accountHash = ByteArray(0),
            clientName = "RuneLite",
            js5MasterIndex = ByteArray(0),
        )

    private fun packet(
        prot: ClientProt,
        server: Boolean,
        payload: ByteArray = ByteArray(0),
        delta: Long = 0,
    ): ByteArray = Rs3RecordingEncoding.record(server, prot.opcode, prot.size, payload, delta)

    private fun write(
        path: Path,
        header: BinaryHeader,
        packets: (OutputStream) -> Unit,
    ) {
        Files.createDirectories(path.parent)
        Files.newOutputStream(path).use { output ->
            val buffer = header.encode(ByteBufAllocator.DEFAULT).buffer
            try {
                buffer.readBytes(output, buffer.readableBytes())
            } finally {
                buffer.release()
            }
            packets(output)
        }
        Files.setLastModifiedTime(path, FileTime.fromMillis(1_000))
    }

    private fun withLibrary(block: (Path, Path) -> Unit) {
        val home = createTempDirectory("rsprox-recordings-test")
        try {
            block(Files.createDirectory(home.resolve("binary")), home.resolve("recordings-index.json"))
        } finally {
            home.toFile().deleteRecursively()
        }
    }
}

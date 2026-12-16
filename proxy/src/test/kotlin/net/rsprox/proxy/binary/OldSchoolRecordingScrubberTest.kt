package net.rsprox.proxy.binary

import io.netty.buffer.ByteBuf
import io.netty.buffer.Unpooled
import io.netty.buffer.UnpooledByteBufAllocator
import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.extensions.pMidiVarLen
import net.rsprot.protocol.Prot
import net.rsprot.protocol.message.IncomingMessage
import net.rsprox.cache.Js5MasterIndex
import net.rsprox.cache.resolver.CacheResolver
import net.rsprox.cache.util.CacheGroupRequest
import net.rsprox.protocol.GamePacketEncoder
import net.rsprox.protocol.game.incoming.model.messaging.MessagePrivate
import net.rsprox.protocol.game.incoming.model.social.FriendListAdd
import net.rsprox.protocol.game.outgoing.model.interfaces.IfSetText
import net.rsprox.protocol.game.outgoing.model.misc.client.PacketGroupStart
import net.rsprox.protocol.game.outgoing.model.misc.client.UrlOpen
import net.rsprox.protocol.game.outgoing.model.misc.player.MessageGame
import net.rsprox.protocol.game.outgoing.model.social.MessagePrivateEcho
import net.rsprox.protocol.game.outgoing.model.varp.VarpSmall
import net.rsprox.protocol.session.AttributeMap
import net.rsprox.protocol.session.Session
import net.rsprox.proxy.cache.CachedCaches
import net.rsprox.proxy.cache.StatefulCacheProvider
import net.rsprox.proxy.huffman.HuffmanProvider
import net.rsprox.proxy.plugin.DecoderLoader
import net.rsprox.proxy.plugin.RevisionDecoder
import net.rsprox.shared.StreamDirection
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals

internal class OldSchoolRecordingScrubberTest {
    @TempDir
    lateinit var directory: Path

    private val caches = CachedCaches(NoCacheRequests)

    init {
        HuffmanProvider.load()
    }

    @TestFactory
    fun recordings(): List<DynamicTest> {
        return (223..243).map { revision ->
            dynamicTest("Revision $revision preserves framing and metadata in both directions") {
                val fixture = Fixture(revision)
                val frames =
                    listOf(
                        fixture.server("MESSAGE_GAME", MessageGame(0, "Welcome, Friend Account.")),
                        fixture.client("FRIENDLIST_ADD", FriendListAdd("Friend Account")),
                        fixture.client("MESSAGE_PRIVATE", MessagePrivate("Friend Account", "Private text")),
                        fixture.server("MESSAGE_PRIVATE_ECHO", MessagePrivateEcho("Friend Account", "Echo text")),
                        fixture.server("IF_SETTEXT", IfSetText(1, 2, "Trade with Friend Account")),
                        fixture.server("URL_OPEN", UrlOpen("https://example.test/private?token=private-token#account")),
                        fixture.server("VARP_SMALL", VarpSmall(1, -7)),
                    )
                val original = fixture.record(frames)
                val input = directory.resolve("$revision.bin")
                val output = directory.resolve("$revision-scrubbed.bin")
                Files.write(input, original)

                assertEquals(6, OldSchoolRecordingScrubber(caches).scrub(input, output))
                assertContentEquals(original, Files.readAllBytes(input))
                assertEquals(fixture.header, readBinaryHeader(output))

                val packets = fixture.read(output)
                val friend = assertIs<FriendListAdd>(packets[1].message)
                assertNotEquals("Friend Account", friend.name)
                assertEquals(MessageGame(0, "Welcome, ${friend.name}."), packets[0].message)
                assertEquals(MessagePrivate(friend.name, "[redacted]"), packets[2].message)
                assertEquals(MessagePrivateEcho(friend.name, "[redacted]"), packets[3].message)
                assertEquals(IfSetText(1, 2, "Trade with ${friend.name}"), packets[4].message)
                assertEquals(UrlOpen("https://example.test"), packets[5].message)
                assertEquals(VarpSmall(1, -7), packets[6].message)
                assertContentEquals(frames.last().payload, packets.last().payload)
                for ((index, packet) in packets.withIndex()) {
                    assertEquals(frames[index].direction, packet.direction)
                    assertEquals(frames[index].prot, packet.prot)
                    assertEquals(fixture.header.timestamp + index + 1, packet.timestamp)
                }
            }
        }
    }

    @Test
    fun `packet groups account for changed payload sizes and interleaved client packets`() {
        val fixture = Fixture(243)
        val text = fixture.server("IF_SETTEXT", IfSetText(1, 2, "Trade with Friend Account"))
        val name = fixture.client("FRIENDLIST_ADD", FriendListAdd("Friend Account"))
        val unchanged = fixture.server("VARP_SMALL", VarpSmall(1, -7))
        val url = fixture.server("URL_OPEN", UrlOpen("https://example.test/private?token=private-token"))
        val length = text.framedSize + url.framedSize + unchanged.framedSize
        val start = fixture.server("PACKET_GROUP_START", PacketGroupStart(length))
        val input = directory.resolve("group.bin")
        val output = directory.resolve("group-scrubbed.bin")
        Files.write(input, fixture.record(listOf(start, text, name, url, unchanged)))

        OldSchoolRecordingScrubber(caches).scrub(input, output)

        val packets = fixture.read(output)
        val group = assertIs<PacketGroupStart>(packets[0].message)
        val expected = packets[1].framedSize + packets[3].framedSize + packets[4].framedSize
        assertEquals(expected, group.length)
        assertEquals(UrlOpen("https://example.test"), packets[3].message)
        assertContentEquals(unchanged.payload, packets[4].payload)
    }

    @Test
    fun `existing outputs and the input itself cannot be overwritten`() {
        val fixture = Fixture(243)
        val input = directory.resolve("source.bin")
        val output = directory.resolve("existing.bin")
        val original = fixture.record(emptyList())
        val existing = byteArrayOf(1, 2, 3)
        Files.write(input, original)
        Files.write(output, existing)
        val scrubber = OldSchoolRecordingScrubber(caches)

        assertFailsWith<IllegalArgumentException> { scrubber.scrub(input, output) }
        assertFailsWith<IllegalArgumentException> { scrubber.scrub(input, input) }
        assertContentEquals(original, Files.readAllBytes(input))
        assertContentEquals(existing, Files.readAllBytes(output))
    }

    @Test
    fun `decoding failure does not leave a partial output`() {
        val fixture = Fixture(243)
        val frame = fixture.client("FRIENDLIST_ADD", FriendListAdd("Friend Account"))
        val original = fixture.record(listOf(frame)).dropLast(1).toByteArray()
        val input = directory.resolve("invalid.bin")
        val output = directory.resolve("invalid-scrubbed.bin")
        Files.write(input, original)

        assertFailsWith<Exception> { OldSchoolRecordingScrubber(caches).scrub(input, output) }
        assertFalse(Files.exists(output))
        assertContentEquals(original, Files.readAllBytes(input))
    }

    @Test
    fun `incomplete packet groups do not produce an output`() {
        val fixture = Fixture(243)
        val frame = fixture.server("VARP_SMALL", VarpSmall(1, -7))
        val start = fixture.server("PACKET_GROUP_START", PacketGroupStart(frame.framedSize + 1))
        val input = directory.resolve("incomplete-group.bin")
        val output = directory.resolve("incomplete-group-scrubbed.bin")
        Files.write(input, fixture.record(listOf(start, frame)))

        assertFailsWith<IllegalArgumentException> { OldSchoolRecordingScrubber(caches).scrub(input, output) }
        assertFalse(Files.exists(output))
    }

    private inner class Fixture(
        revision: Int,
    ) {
        val header =
            BinaryHeader(
                BinaryHeader.HEADER_VERSION,
                revision,
                1,
                0,
                0,
                1_000,
                367,
                0,
                0,
                "oldschool367.runescape.com",
                "",
                1,
                byteArrayOf(0x10, 0x20, 0x30, 0x40),
                "RuneLite",
                byteArrayOf(),
            )
        private val encoder: GamePacketEncoder = oldSchoolRecordingEncoder(revision, HuffmanProvider.get())
        private val decoder: RevisionDecoder

        init {
            val cache = StatefulCacheProvider(caches)
            cache.update(Js5MasterIndex(revision, byteArrayOf()))
            val loader = DecoderLoader()
            loader.load(cache, revision)
            decoder = loader.getDecoder(revision, cache)
        }

        fun client(
            name: String,
            message: IncomingMessage,
        ): Frame {
            val prot =
                decoder.gameClientProtProvider
                    .allProts()
                    .filterIsInstance<Prot>()
                    .single { it.toString() == name }
            return Frame(StreamDirection.CLIENT_TO_SERVER, prot, encoder.encode(prot, message))
        }

        fun server(
            name: String,
            message: IncomingMessage,
        ): Frame {
            val prot =
                decoder.gameServerProtProvider
                    .allProts()
                    .filterIsInstance<Prot>()
                    .single { it.toString() == name }
            return Frame(StreamDirection.SERVER_TO_CLIENT, prot, encoder.encode(prot, message))
        }

        fun record(frames: List<Frame>): ByteArray {
            val buffer = header.encode(UnpooledByteBufAllocator.DEFAULT).buffer
            try {
                for (frame in frames) {
                    val server = frame.direction == StreamDirection.SERVER_TO_CLIENT
                    buffer.pMidiVarLen((1 shl 1) or if (server) 1 else 0)
                    if (server && frame.prot.opcode >= 128) {
                        buffer.writeByte(128 + (frame.prot.opcode ushr 8))
                    }
                    buffer.writeByte(frame.prot.opcode)
                    when (frame.prot.size) {
                        Prot.VAR_BYTE -> buffer.writeByte(frame.payload.size)
                        Prot.VAR_SHORT -> buffer.writeShort(frame.payload.size)
                    }
                    buffer.writeBytes(frame.payload)
                }
                return ByteArray(buffer.readableBytes()).also(buffer::readBytes)
            } finally {
                buffer.release()
            }
        }

        fun read(path: Path): List<Decoded> {
            val buffer = Unpooled.wrappedBuffer(Files.readAllBytes(path))
            try {
                val decodedHeader = decodeBinaryHeader(buffer)
                val session = Session(decodedHeader.localPlayerIndex, AttributeMap())
                return BinaryStream(buffer)
                    .toBinaryPacketSequence(header, decoder.gameClientProtProvider, decoder.gameServerProtProvider)
                    .map { packet ->
                        val payload = JagByteBuf(packet.payload.duplicate())
                        val message =
                            if (packet.direction == StreamDirection.CLIENT_TO_SERVER) {
                                decoder.decodeClientPacket(packet.prot.opcode, payload, session)
                            } else {
                                decoder.decodeServerPacket(packet.prot.opcode, payload, session)
                            }
                        assertEquals(0, payload.readableBytes(), "Unread ${packet.prot} payload")
                        val bytes = ByteArray(packet.size)
                        packet.payload.getBytes(packet.payload.readerIndex(), bytes)
                        Decoded(packet.epochTimeMillis, packet.direction, packet.prot, bytes, message)
                    }.toList()
            } finally {
                buffer.release()
            }
        }
    }

    private data class Frame(
        val direction: StreamDirection,
        val prot: Prot,
        val payload: ByteArray,
    ) {
        val framedSize: Int
            get() = payload.size + headerSize(prot)
    }

    private data class Decoded(
        val timestamp: Long,
        val direction: StreamDirection,
        val prot: Prot,
        val payload: ByteArray,
        val message: IncomingMessage,
    ) {
        val framedSize: Int
            get() = payload.size + headerSize(prot)
    }

    private object NoCacheRequests : CacheResolver {
        override fun get(
            masterIndex: Js5MasterIndex,
            archive: Int,
            group: Int,
        ): ByteBuf? {
            error("This recording must not request cache data")
        }

        override fun getBulk(
            masterIndex: Js5MasterIndex,
            requests: List<CacheGroupRequest>,
        ): Map<CacheGroupRequest, ByteBuf> {
            error("This recording must not request cache data")
        }
    }

    private companion object {
        fun headerSize(prot: Prot): Int {
            val lengthSize =
                when (prot.size) {
                    Prot.VAR_BYTE -> 1
                    Prot.VAR_SHORT -> 2
                    else -> 0
                }
            return (if (prot.opcode >= 128) 2 else 1) + lengthSize
        }
    }
}

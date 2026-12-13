package net.rsprox.proxy.rs3.binary

import io.netty.buffer.Unpooled
import io.netty.buffer.UnpooledByteBufAllocator
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprot.crypto.cipher.NopStreamCipher
import net.rsprot.protocol.Prot
import net.rsprot.protocol.message.IncomingMessage
import net.rsprox.cache.api.rs3.Rs3AppearanceItem
import net.rsprox.cache.api.rs3.Rs3BaseVarType
import net.rsprox.cache.api.rs3.Rs3NpcDefinition
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.cache.api.rs3.Rs3QuickChatPhrase
import net.rsprox.cache.api.rs3.Rs3VarbitDefinition
import net.rsprox.cache.api.rs3.Rs3VariableDefinition
import net.rsprox.cache.api.rs3.Rs3VariableDomain
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage
import net.rsprox.protocol.rs3.buffer.gStringCp1252
import net.rsprox.protocol.rs3.buffer.pStringCp1252
import net.rsprox.protocol.rs3.game.incoming.model.chat.MessagePublic
import net.rsprox.protocol.rs3.game.incoming.model.social.FriendListAdd
import net.rsprox.protocol.rs3.game.outgoing.model.misc.player.MessageGame
import net.rsprox.protocol.rs3.game.outgoing.model.social.MessagePrivate
import net.rsprox.protocol.session.AttributeMap
import net.rsprox.protocol.session.Session
import net.rsprox.proxy.binary.BinaryHeader
import net.rsprox.proxy.binary.BinaryStream
import net.rsprox.proxy.binary.readBinaryHeader
import net.rsprox.proxy.huffman.HuffmanProvider
import net.rsprox.proxy.rs3.Rs3DecoderLoader
import net.rsprox.proxy.rs3.replay.Rs3ReplayRecording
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

internal class RuneScapeRecordingScrubberTest {
    @TempDir
    lateinit var directory: Path

    init {
        HuffmanProvider.load()
    }

    @TestFactory
    fun recordings(): List<DynamicTest> {
        return listOf(950, 951, 952, 66486, 66487, 66488).map { revision ->
            dynamicTest("Revision $revision scrubs lobby and game while retaining the account hash") {
                val fixture = Fixture(revision)
                val original = fixture.recording()
                val input = directory.resolve("$revision.bin")
                val output = directory.resolve("$revision-scrubbed.bin")
                Files.write(input, original)
                RuneScapeRecordingScrubber { Definitions }.scrub(input, output)
                assertContentEquals(original, Files.readAllBytes(input))
                assertEquals(fixture.header, readBinaryHeader(output))

                val buffer = Unpooled.wrappedBuffer(Files.readAllBytes(output))
                try {
                    val header = BinaryHeader.decode(buffer.toJagByteBuf())
                    val replay = Rs3ReplayRecording.read(header, BinaryStream(buffer.duplicate()))
                    assertEquals("PlayerName", runeScapeLobbyName(replay.lobbySuccess))
                    assertContentEquals(ByteArray(3) { -1 }, replay.lobbySuccess.copyOfRange(4, 7))
                    assertContentEquals(ByteArray(4), replay.lobbySuccess.copyOfRange(38, 42))
                    assertContentEquals(ByteArray(3) { -1 }, replay.gameSuccess.copyOfRange(10, 13))
                    val variables = Unpooled.wrappedBuffer(replay.variableBlocks.single())
                    try {
                        assertEquals(1, variables.readUnsignedByte().toInt())
                        assertEquals(10, variables.readUnsignedShort())
                        assertEquals("Welcome PlayerName", variables.toJagByteBuf().gStringCp1252())
                        assertEquals(0, variables.readableBytes())
                    } finally {
                        variables.release()
                    }
                    val messages = fixture.decode(buffer)
                    assertEquals(MessageGame(0, 0, 0, null, null, "Hello PlayerName"), messages[0])
                    val friend = assertIs<FriendListAdd>(messages[1])
                    assertNotEquals("Other Player", friend.name)
                    assertEquals(MessagePublic(0, 0, "[redacted]"), messages[2])
                    assertEquals(MessagePrivate(1, friend.name, friend.name, 367, 7, 0, "[redacted]"), messages[3])
                } finally {
                    buffer.release()
                }
            }
        }
    }

    @Test
    fun `existing outputs are not overwritten and incomplete inputs publish no file`() {
        val fixture = Fixture(952)
        val input = directory.resolve("original.bin")
        val output = directory.resolve("existing.bin")
        val original = fixture.recording()
        Files.write(input, original)
        Files.write(output, byteArrayOf(42))
        val scrubber = RuneScapeRecordingScrubber { Definitions }
        assertFailsWith<IllegalArgumentException> { scrubber.scrub(input, output) }
        assertFailsWith<IllegalArgumentException> { scrubber.scrub(input, input) }
        assertContentEquals(byteArrayOf(42), Files.readAllBytes(output))
        assertContentEquals(original, Files.readAllBytes(input))

        val invalid = directory.resolve("incomplete.bin")
        val target = directory.resolve("incomplete-scrubbed.bin")
        Files.write(invalid, original.dropLast(1).toByteArray())
        assertFailsWith<Exception> { scrubber.scrub(invalid, target) }
        assertFalse(Files.exists(target))
    }

    private class Fixture(
        revision: Int,
    ) {
        val header =
            BinaryHeader(
                BinaryHeader.HEADER_VERSION,
                revision,
                1,
                255,
                255,
                1_000,
                367,
                0,
                0,
                "world367.runescape.com",
                "",
                1,
                byteArrayOf(1, 2, 3, 4),
                "RS3 Native",
                byteArrayOf(),
            )
        private val decoder = Rs3DecoderLoader.load(revision, HuffmanProvider.get()) { NopStreamCipher }
        private val encoder = runeScapeRecordingEncoder(revision, HuffmanProvider.get(), Definitions)

        fun recording(): ByteArray {
            val buffer = header.encode(UnpooledByteBufAllocator.DEFAULT).buffer
            try {
                buffer.writeBytes(Rs3RecordingEncoding.initialization(false, 0, lobby()))
                buffer.writeBytes(packet("MESSAGE_GAME", MessageGame(0, 0, 0, null, null, "Hello Local Account"), 0))
                buffer.writeBytes(Rs3RecordingEncoding.initialization(true, 0, game()))
                val variables =
                    Rs3RecordingEncoding.bytes {
                        it.writeByte(1)
                        it.writeShort(10)
                        it.toJagByteBuf().pStringCp1252("Welcome Local Account")
                    }
                buffer.writeBytes(Rs3RecordingEncoding.initialization(true, 1, variables))
                val transfer =
                    Rs3RecordingEncoding.bytes {
                        it.writeByte(Rs3RecordingEncoding.VERSION)
                        it.writeShort(367)
                        it.writeShort(43594)
                        it.writeShort(1)
                        it.writeShort(1)
                        it.writeLong(1_100)
                        it.writeLong(100)
                        it.writeBoolean(false)
                        it.writeShort(1)
                        it.writeInt(variables.size)
                    }
                buffer.writeBytes(
                    Rs3RecordingEncoding.record(true, Rs3RecordingProt.LOBBY_TRANSFER.opcode, -2, transfer, 100),
                )
                buffer.writeBytes(packet("FRIENDLIST_ADD", FriendListAdd("Other Player"), 1))
                buffer.writeBytes(packet("MESSAGE_PUBLIC", MessagePublic(0, 0, "Personal text"), 2))
                buffer.writeBytes(
                    packet(
                        "MESSAGE_PRIVATE",
                        MessagePrivate(1, "Other Player", "Other Player", 367, 7, 0, "Private text"),
                        3,
                    ),
                )
                return ByteArray(buffer.readableBytes()).also(buffer::readBytes)
            } finally {
                buffer.release()
            }
        }

        private fun packet(
            name: String,
            message: IncomingMessage,
            delta: Long,
        ): ByteArray {
            val server = message is IncomingServerGameMessage
            val provider = if (server) decoder.gameServerProtProvider else decoder.gameClientProtProvider
            val prot = provider.allProts().filterIsInstance<Prot>().single { it.toString() == name }
            return Rs3RecordingEncoding.record(server, prot.opcode, prot.size, encoder.encode(prot, message), delta)
        }

        private fun lobby(): ByteArray {
            return Rs3RecordingEncoding.bytes {
                it.writeZero(48)
                it.setMedium(4, 12345)
                it.setInt(38, 0xC633640A.toInt())
                val target = it.toJagByteBuf()
                target.pStringCp1252("Local Account", versioned = true)
                target.p1(0)
                target.p4(100)
                target.p2(367)
                target.pStringCp1252("world367.runescape.com", versioned = true)
                target.p2(43594)
                target.p2(443)
                target.p8(0)
                target.p8(0)
            }
        }

        private fun game(): ByteArray {
            return Rs3RecordingEncoding.bytes {
                it.writeZero(14)
                it.setShort(7, 1)
                it.setMedium(10, 12345)
                it.toJagByteBuf().pStringCp1252("Local Account joined")
                it.writeZero(6 + 16)
            }
        }

        fun decode(buffer: io.netty.buffer.ByteBuf): List<IncomingMessage> {
            var client = Session(-1, AttributeMap())
            var server = Session(-1, AttributeMap())
            val result = mutableListOf<IncomingMessage>()
            val initialization = Rs3RecordingInitialization(header)
            for (packet in BinaryStream(buffer).toBinaryPacketSequence(
                header,
                decoder.gameClientProtProvider,
                Rs3RecordingProt.provider(decoder.gameServerProtProvider),
            )) {
                when (packet.prot) {
                    Rs3RecordingProt.LOGIN_INITIALIZATION -> initialization.initialization(packet.payload)
                    Rs3RecordingProt.LOBBY_TRANSFER -> {
                        initialization.transfer(packet.payload, packet.epochTimeMillis)
                        client = Session(1, AttributeMap())
                        server = Session(1, AttributeMap())
                    }
                    else ->
                        result +=
                            if (packet.direction == StreamDirection.SERVER_TO_CLIENT) {
                                decoder.serverPacketDecoder.decode(
                                    packet.prot.opcode,
                                    packet.payload.toJagByteBuf(),
                                    server,
                                )
                            } else {
                                decoder.clientPacketDecoder.decode(
                                    packet.prot.opcode,
                                    packet.payload.toJagByteBuf(),
                                    client,
                                )
                            }
                }
            }
            initialization.finish()
            return result
        }
    }

    private object Definitions : Rs3PacketDefinitions {
        override val equipmentSlotKinds: List<Int> = emptyList()

        override fun getItem(id: Int): Rs3AppearanceItem {
            error("Not used")
        }

        override fun getNpc(id: Int): Rs3NpcDefinition {
            error("Not used")
        }

        override fun getVarbit(id: Int): Rs3VarbitDefinition {
            error("Not used")
        }

        override fun getQuickChatPhrase(id: Int): Rs3QuickChatPhrase {
            error("Not used")
        }

        override fun getVariableOrNull(
            domain: Rs3VariableDomain,
            id: Int,
        ): Rs3VariableDefinition? {
            return if (domain == Rs3VariableDomain.CLIENT && id == 10) {
                Rs3VariableDefinition(36, Rs3BaseVarType.STRING)
            } else {
                null
            }
        }
    }
}

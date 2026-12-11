package net.rsprox.protocol.encoder

import io.netty.buffer.Unpooled
import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.message.IncomingMessage
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.protocol.rs3.cache.rs3PacketDefinitions
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.extendedinfo.PlayerExtendedInfo
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.rs3AppearanceDefinitions
import net.rsprox.protocol.rs3.game.outgoing.model.info.playerinfo.rs3PlayerInfoInitPending
import net.rsprox.protocol.rs3.game.outgoing.model.world.WorldlistFetchReply
import net.rsprox.protocol.session.AttributeMap
import net.rsprox.protocol.session.Session
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

public abstract class Rs3ServerEncoderTest<P>(
    revision: Int,
    isBeta: Boolean = false,
) where P : Enum<P>, P : ClientProt {
    protected val definitions: Rs3PacketDefinitions = Rs3EncoderFixtureDefinitions
    protected val huffman: HuffmanCodec =
        Unpooled.wrappedBuffer(ByteArray(256) { 8 }).let { table ->
            try {
                HuffmanCodec.create(table)
            } finally {
                table.release()
            }
        }

    protected abstract val codec: PacketCodec<P>

    protected abstract fun encodeWorldList(chunks: List<WorldlistFetchReply>): List<ByteArray>

    private val fixtures = rs3ServerFixtures(revision, isBeta)

    @Test
    public fun `every registered server decoder and encoder has a fixture`() {
        assertEquals(codec.registeredDecoders(), codec.supportedPackets())
        assertEquals(codec.supportedPackets(), fixtures.map { it.packet }.toSet())
    }

    @TestFactory
    public fun serverPackets(): List<DynamicTest> {
        return fixtures.map { fixture ->
            dynamicTest(fixture.packet) {
                val packet = codec.packet(fixture.packet)
                val session = newSession()
                if (fixture.packet == "PLAYER_INFO" || fixture.packet == "NPC_INFO_V2") {
                    val rebuild = codec.packet("REBUILD_NORMAL")
                    session.rs3PlayerInfoInitPending = true
                    decode(rebuild, codec.encode(rebuild, rs3InitialRebuild()), session)
                }
                val encoded = codec.encode(packet, fixture.message)
                val decoded = decode(packet, encoded, session)
                fixture.assertModel(fixture.message, decoded)
                assertContentEquals(encoded, codec.encode(packet, decoded))
            }
        }
    }

    @Test
    public fun `player extension bytes survive decoding`() {
        val rebuild = codec.packet("REBUILD_NORMAL")
        val packet = codec.packet("PLAYER_INFO")
        val extensions =
            listOf(
                PlayerExtendedInfo.Variables(full = false, entries = emptyList(), reservedPrefix = 0x1234),
                PlayerExtendedInfo.HeadIcons(update = true, slots = emptyList(), trailingBytes = listOf(0x10, 0xAB)),
                PlayerExtendedInfo.SayV2(text = "Fixture", flags = 0xFF),
            )
        for (extension in extensions) {
            val session = newSession()
            session.rs3PlayerInfoInitPending = true
            decode(rebuild, codec.encode(rebuild, rs3InitialRebuild()), session)
            val message = rs3PlayerInfoWithExtension(extension)
            val bytes = codec.encode(packet, message)
            val decoded = decode(packet, bytes, session)
            assertEquals(message, decoded)
            assertContentEquals(bytes, codec.encode(packet, decoded))
        }
    }

    @Test
    public fun `split world-list reply can be decoded across chunks`() {
        val packet = codec.packet("WORLDLIST_FETCH_REPLY")
        val session = newSession()
        val reply = rs3WorldListFixture()
        val first = WorldlistFetchReply(0, 3, 3, null)
        val last = WorldlistFetchReply(1, reply.chunkLength - 3, reply.chunkLength, reply.reply)
        val (firstBytes, lastBytes) = encodeWorldList(listOf(first, last))
        assertEquals(first, decode(packet, firstBytes, session))
        assertEquals(last, decode(packet, lastBytes, session))
    }

    private fun newSession(): Session {
        return Session(1, AttributeMap()).apply {
            rs3PacketDefinitions = definitions
            rs3AppearanceDefinitions = definitions
        }
    }

    private fun decode(
        packet: P,
        bytes: ByteArray,
        session: Session,
    ): IncomingMessage {
        val buffer = Unpooled.wrappedBuffer(bytes)
        try {
            val decoded = codec.decode(packet.opcode, JagByteBuf(buffer), session)
            assertEquals(0, buffer.readableBytes(), "Unread payload")
            return decoded
        } finally {
            buffer.release()
        }
    }
}

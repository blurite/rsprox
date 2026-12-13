package net.rsprox.protocol.encoder

import io.netty.buffer.Unpooled
import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ClientProt
import net.rsprot.protocol.message.IncomingMessage
import net.rsprox.cache.api.CacheProvider
import net.rsprox.protocol.MessageDecoderRepository
import net.rsprox.protocol.game.incoming.model.messaging.MessagePublic
import net.rsprox.protocol.game.incoming.model.misc.client.ReflectionCheckReply
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfoDecoder
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoV2Decoder
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoDecoder
import net.rsprox.protocol.game.outgoing.model.misc.player.MessageGame
import net.rsprox.protocol.game.outgoing.model.zone.header.UpdateZonePartialEnclosedV2
import net.rsprox.protocol.session.AttributeMap
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.session.allocateWorld
import net.rsprox.protocol.session.getReflectionChecks
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

public class PacketCodec<P>(
    packets: List<P>,
    internal val encode: (P, IncomingMessage) -> ByteArray,
    internal val decode: (Int, JagByteBuf, Session) -> IncomingMessage,
    internal val supports: (P) -> Boolean,
    private val decoderRepository: () -> MessageDecoderRepository<P>,
) where P : Enum<P>, P : ClientProt {
    private val byName = packets.associateBy { it.name }

    internal fun packet(name: String): P {
        return byName.getValue(name)
    }

    internal fun supportedPackets(): Set<String> {
        return byName.values.filter(supports).mapTo(mutableSetOf()) { it.name }
    }

    internal fun registeredDecoders(): Set<String> {
        val repository = decoderRepository()
        return byName.values
            .filter { it.opcode >= 0 && runCatching { repository.getDecoder(it.opcode) }.isSuccess }
            .mapTo(mutableSetOf()) { it.name }
    }
}

public abstract class GamePacketEncoderTest<C, S>(
    revision: Int,
    private val entityInfoPackets: Set<String>,
    private val worldEntityPackets: Set<String>,
    private val enclosedPackets: Set<String> = emptySet(),
) where C : Enum<C>, C : ClientProt, S : Enum<S>, S : ClientProt {
    protected val cache: CacheProvider = CacheProvider { error("This fixture does not use a game cache") }
    protected val huffman: HuffmanCodec =
        Unpooled.wrappedBuffer(ByteArray(256) { 8 }).let { table ->
            try {
                HuffmanCodec.create(table)
            } finally {
                table.release()
            }
        }

    protected abstract val client: PacketCodec<C>
    protected abstract val server: PacketCodec<S>

    protected abstract fun createPlayerInfoDecoder(): PlayerInfoV2Decoder

    protected abstract fun createNpcInfoDecoder(): NpcInfoDecoder

    protected abstract fun createWorldEntityInfoDecoder(): WorldEntityInfoDecoder

    private val extraWorld = revision <= 234

    private val clientFixtures =
        clientActionFixtures(revision) + clientInteractionFixtures(revision) + clientPacketFixtures(revision)

    private val zoneFixtures = enclosedZoneFixtures(revision)

    private val serverFixtures =
        serverEntityFixtures(revision) +
            serverInterfaceFixtures(revision) +
            serverPacketFixtures(revision) +
            serverSocialFixtures(revision) +
            serverWorldFixtures(revision) +
            if (revision >= 242) listOf(zoneFixtures.single { it.enclosedPacket == "OBJ_ADD_V3" }) else emptyList()

    private val excludedServerDecoders =
        when (revision) {
            in 223..226 -> emptySet()
            in 227..241 -> setOf("PACKET_GROUP_END")
            else -> setOf("PACKET_GROUP_END", "LOC_MERGE")
        }

    @TestFactory
    public fun clientPackets(): List<DynamicTest> {
        return clientFixtures.map { fixture ->
            dynamicTest(fixture.packet) { verifyRoundTrip(fixture, client) }
        }
    }

    @TestFactory
    public fun serverPackets(): List<DynamicTest> {
        return serverFixtures.map { fixture ->
            dynamicTest(fixture.packet) { verifyRoundTrip(fixture, server) }
        }
    }

    @TestFactory
    public fun enclosedZonePackets(): List<DynamicTest> {
        return zoneFixtures.map { fixture ->
            val nestedName =
                fixture.enclosedPacket
                    ?: (fixture.message as UpdateZonePartialEnclosedV2).packets.single()::class.simpleName
            dynamicTest("Enclosed $nestedName") { verifyRoundTrip(fixture, server) }
        }
    }

    @Test
    public fun `every encoder has a fixture`() {
        assertEquals(client.supportedPackets(), clientFixtures.map { it.packet }.toSet())
        val nestedFixtures = zoneFixtures.mapNotNull { it.enclosedPacket }
        assertEquals(
            server.supportedPackets(),
            serverFixtures.map { it.packet }.toSet() + entityInfoPackets + enclosedPackets + nestedFixtures,
        )
    }

    @Test
    public fun registeredDecoderCoverage() {
        assertEquals(client.registeredDecoders(), client.supportedPackets())
        val registered = server.registeredDecoders()
        assertEquals(
            registered - excludedServerDecoders,
            registered.intersect(server.supportedPackets()) + worldEntityPackets,
        )
    }

    @Test
    public fun `encoding rejects a wrong model or an oversized payload`() {
        assertFailsWith<IllegalArgumentException> {
            client.encode(client.packet("MESSAGE_PRIVATE"), MessageGame(1, "Hello"))
        }
        assertFailsWith<IllegalArgumentException> {
            client.encode(client.packet("MESSAGE_PUBLIC"), MessagePublic(0, 0, 0, "X".repeat(256), null, -1))
        }
        assertFailsWith<IllegalArgumentException> {
            server.encode(server.packet("PLAYER_INFO_V2"), MessageGame(1, "Hello"))
        }
    }

    private fun <P> verifyRoundTrip(
        fixture: PacketFixture,
        codec: PacketCodec<P>,
    ) where P : Enum<P>, P : ClientProt {
        val packet = codec.packet(fixture.packet)
        val payload = codec.encode(packet, fixture.message)

        val session = Session(1, AttributeMap())
        session.allocateFixtureWorld(-1)
        if (extraWorld) {
            session.allocateFixtureWorld(17)
        }
        val reply = fixture.message as? ReflectionCheckReply
        if (reply != null) {
            session.getReflectionChecks()[reply.id] = reply.result.map { it.check }
        }

        val buffer = Unpooled.wrappedBuffer(payload)
        try {
            val decoded = codec.decode(packet.opcode, JagByteBuf(buffer), session)
            fixture.assertModel(fixture.message, decoded)
            assertContentEquals(payload, codec.encode(packet, decoded))
            assertEquals(0, buffer.readableBytes(), "Unread payload")
        } finally {
            buffer.release()
        }
    }

    private fun Session.allocateFixtureWorld(index: Int) {
        allocateWorld(
            index,
            createPlayerInfoDecoder(),
            createNpcInfoDecoder(),
            createWorldEntityInfoDecoder(),
            sizeX = 104,
            sizeZ = 104,
        )
    }
}

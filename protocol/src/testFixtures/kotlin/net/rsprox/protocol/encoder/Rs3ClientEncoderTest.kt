package net.rsprox.protocol.encoder

import io.netty.buffer.Unpooled
import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprot.protocol.ClientProt
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.protocol.rs3.cache.rs3PacketDefinitions
import net.rsprox.protocol.session.AttributeMap
import net.rsprox.protocol.session.Session
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

public abstract class Rs3ClientEncoderTest<P>(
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

    private val fixtures = rs3ClientFixtures(revision, isBeta)

    @Test
    public fun `every registered client decoder and encoder has a fixture`() {
        assertEquals(codec.registeredDecoders(), codec.supportedPackets())
        assertEquals(codec.supportedPackets(), fixtures.map { it.packet }.toSet())
    }

    @TestFactory
    public fun clientPackets(): List<DynamicTest> {
        return fixtures.map { fixture ->
            dynamicTest(fixture.packet) {
                val packet = codec.packet(fixture.packet)
                val encoded = codec.encode(packet, fixture.message)
                val session = Session(1, AttributeMap())
                session.rs3PacketDefinitions = definitions
                val buffer = Unpooled.wrappedBuffer(encoded)
                try {
                    val decoded = codec.decode(packet.opcode, JagByteBuf(buffer), session)
                    fixture.assertModel(fixture.message, decoded)
                    assertEquals(0, buffer.readableBytes(), "Unread payload")
                    assertContentEquals(encoded, codec.encode(packet, decoded))
                } finally {
                    buffer.release()
                }
            }
        }
    }
}

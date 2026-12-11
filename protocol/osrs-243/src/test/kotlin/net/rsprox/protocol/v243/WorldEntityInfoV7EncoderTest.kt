package net.rsprox.protocol.v243

import io.netty.buffer.Unpooled
import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprox.cache.api.CacheProvider
import net.rsprox.protocol.common.CoordFine
import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.encoder.fixtureBytes
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.EnabledOpsExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SequenceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityCoordDelta
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV7
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityMovement
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityUpdateType
import net.rsprox.protocol.session.AttributeMap
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.session.allocateWorld
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.v243.game.outgoing.encoder.codec.info.WorldEntityInfoV7Encoder
import net.rsprox.protocol.v243.game.outgoing.model.info.npcinfo.NpcInfoClient
import net.rsprox.protocol.v243.game.outgoing.model.info.playerinfo.PlayerInfoClient
import net.rsprox.protocol.v243.game.outgoing.model.info.worldentityinfo.WorldEntityInfoClient
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

internal class WorldEntityInfoV7EncoderTest {
    @Test
    fun `encodes additions movement and removals across ticks`() {
        val cache = CacheProvider { error("No cache is needed for this fixture") }
        val table = Unpooled.wrappedBuffer(ByteArray(256) { 8 })
        val huffman =
            try {
                HuffmanCodec.create(table)
            } finally {
                table.release()
            }
        val encoder = WorldEntityInfoV7Encoder()
        val reencoder = WorldEntityInfoV7Encoder()
        val decoder = ServerPacketDecoderServiceV243(huffman, cache)
        val session = Session(1, AttributeMap())
        val world =
            session.allocateWorld(
                -1,
                PlayerInfoClient(1, huffman),
                NpcInfoClient(cache),
                WorldEntityInfoClient(),
            )
        world.baseX = 32
        world.baseZ = 16
        val base = CoordGrid(0, 32, 16)
        val origin = CoordFine(4096, 0, 2048)
        val firstEntity =
            WorldEntityUpdateType.LowResolutionToHighResolutionV4(
                -1,
                16,
                8,
                7,
                1,
                CoordFine(4099, 0, 2050),
                listOf(EnabledOpsExtendedInfo(31), SequenceExtendedInfo(321, 4)),
                WorldEntityCoordDelta(0x92, 3, 0, 2, 7),
            )
        val secondEntity = WorldEntityUpdateType.LowResolutionToHighResolutionV4(10, 8, 8, 0, 0, origin, emptyList())
        val first = WorldEntityInfoV7(emptySet(), mapOf(17 to firstEntity, 5 to secondEntity))
        val movement = WorldEntityUpdateType.ActiveV3(6, CoordFine(4100, 130, 2050), false, emptyList())
        val second =
            WorldEntityInfoV7(
                emptySet(),
                mapOf(17 to movement, 5 to WorldEntityUpdateType.Idle),
                emptyList(),
                listOf(
                    WorldEntityMovement(
                        17,
                        WorldEntityMovement.Command.FineStep(2, WorldEntityCoordDelta(0x4A, 1, 130, 0, -1)),
                    ),
                    WorldEntityMovement(5, WorldEntityMovement.Command.Idle()),
                ),
            )
        val third = WorldEntityInfoV7(setOf(5), mapOf(17 to secondEntity, 9 to secondEntity), listOf(9, 17))
        val fixtures =
            listOf(
                first to "00 00 11 01 7d ff ff 5f 92 00 03 02 00 07 61 01 c1 04 00 05 00 80 00 0a 6f 00",
                second to "02 02 4a 00 01 00 82 ff 00 01 00",
                third to "01 00 00 09 00 80 00 0a 6f 00 00 11 00 80 00 0a 6f 00",
            )

        for ((expected, hex) in fixtures) {
            val payload = encoder.encode(expected, base)
            assertContentEquals(fixtureBytes(hex), payload)
            val buffer = Unpooled.wrappedBuffer(payload)
            try {
                val actual =
                    assertIs<WorldEntityInfoV7>(
                        decoder.decode(GameServerProt.WORLDENTITY_INFO_V7.opcode, JagByteBuf(buffer), session),
                    )
                assertEquals(expected.earlyRemovals, actual.earlyRemovals)
                assertEquals(expected.additionOrder, actual.additionOrder)
                if (expected.retained.isNotEmpty()) assertEquals(expected.retained, actual.retained)
                assertEquals(expected.updates.keys, actual.updates.keys)
                for ((index, update) in expected.updates) {
                    val decoded = actual.updates.getValue(index)
                    when (update) {
                        is WorldEntityUpdateType.ActiveV3 -> {
                            assertIs<WorldEntityUpdateType.ActiveV3>(decoded)
                            assertEquals(update.angle, decoded.angle)
                            assertEquals(update.coordFine, decoded.coordFine)
                            assertEquals(update.teleport, decoded.teleport)
                            assertEquals(update.extendedInfo, decoded.extendedInfo)
                        }
                        is WorldEntityUpdateType.LowResolutionToHighResolutionV4 -> {
                            assertIs<WorldEntityUpdateType.LowResolutionToHighResolutionV4>(decoded)
                            assertEquals(update.id, decoded.id)
                            assertEquals(update.sizeX, decoded.sizeX)
                            assertEquals(update.sizeZ, decoded.sizeZ)
                            assertEquals(update.angle, decoded.angle)
                            assertEquals(update.priority, decoded.priority)
                            update.coordinateDelta?.let { assertEquals(it, decoded.coordinateDelta) }
                            assertEquals(update.coordFine, decoded.coordFine)
                            assertEquals(update.extendedInfo.size, decoded.extendedInfo.size)
                            if (update.extendedInfo.isNotEmpty()) {
                                val expectedOps = assertIs<EnabledOpsExtendedInfo>(update.extendedInfo[0])
                                val actualOps = assertIs<EnabledOpsExtendedInfo>(decoded.extendedInfo[0])
                                assertEquals(expectedOps.value, actualOps.value)
                                assertEquals(update.extendedInfo[1], decoded.extendedInfo[1])
                            }
                        }
                        else -> assertEquals(update, decoded)
                    }
                }
                assertEquals(0, buffer.readableBytes())
                assertContentEquals(payload, reencoder.encode(actual, base))
            } finally {
                buffer.release()
            }
        }

        assertFailsWith<IllegalArgumentException> { encoder.encode(WorldEntityInfoV7(setOf(42), emptyMap()), base) }
        assertContentEquals(
            byteArrayOf(2, 1, 0, 1, 0),
            encoder.encode(
                WorldEntityInfoV7(
                    emptySet(),
                    mapOf(9 to WorldEntityUpdateType.Idle, 17 to WorldEntityUpdateType.Idle),
                ),
                base,
            ),
        )
    }
}

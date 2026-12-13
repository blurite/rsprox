package net.rsprox.protocol.v236

import io.netty.buffer.Unpooled
import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprox.cache.api.CacheProvider
import net.rsprox.protocol.common.CoordFine
import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfoMovement
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcUpdateType
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoMovementV2
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoV2
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerUpdateType
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.util.PlayerInfoInitBlock
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SayExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SequenceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV6
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfoV7
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityUpdateType
import net.rsprox.protocol.session.AttributeMap
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.session.allocateWorld
import net.rsprox.protocol.session.setNpcInfoBaseCoord
import net.rsprox.protocol.v236.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.v236.game.outgoing.encoder.codec.info.WorldEntityInfoV6Encoder
import net.rsprox.protocol.v236.game.outgoing.encoder.codec.info.WorldEntityInfoV7Encoder
import net.rsprox.protocol.v236.game.outgoing.model.info.npcinfo.NpcInfoClient
import net.rsprox.protocol.v236.game.outgoing.model.info.playerinfo.PlayerInfoClient
import net.rsprox.protocol.v236.game.outgoing.model.info.worldentityinfo.WorldEntityInfoClient
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class EntityInfoEncoderV236Test {
    private val cache = CacheProvider { error("Test requires no game cache") }
    private val huffman =
        Unpooled.wrappedBuffer(ByteArray(256) { 8 }).let { table ->
            try {
                HuffmanCodec.create(table)
            } finally {
                table.release()
            }
        }
    private val encoder = GamePacketEncoderV236(huffman)
    private val decoder = ServerPacketDecoderServiceV236(huffman, cache)
    private val base = CoordGrid(0, 32, 16)

    @Test
    fun playerInfo() {
        val extensions = listOf(SequenceExtendedInfo(321, 4), SayExtendedInfo("Player fixture"))
        roundTripPlayerInfo(extensions)
    }

    @TestFactory
    fun npcInfo() =
        listOf(GameServerProt.NPC_INFO_LARGE_V5, GameServerProt.NPC_INFO_SMALL_V5).map { prot ->
            dynamicTest(prot.name) {
                roundTripNpcInfo(prot, listOf(SayExtendedInfo("NPC fixture")))
            }
        }

    @Test
    fun worldEntityInfoV6() {
        val session = newSession()
        val encoder = WorldEntityInfoV6Encoder()
        val reencoder = WorldEntityInfoV6Encoder()
        val coord = CoordFine(4099, 0, 2050)
        val addition =
            WorldEntityUpdateType.LowResolutionToHighResolutionV4(
                372,
                16,
                8,
                7,
                1,
                coord,
                listOf(SequenceExtendedInfo(321, 4)),
            )
        val spawn = WorldEntityInfoV6(emptySet(), mapOf(17 to addition), listOf(17))
        val prot = GameServerProt.WORLDENTITY_INFO_V6
        val payload = encoder.encode(spawn, base)
        val decoded = assertIs<WorldEntityInfoV6>(decode(prot, payload, session))
        assertEquals(listOf(17), decoded.additionOrder)
        val spawned = assertIs<WorldEntityUpdateType.LowResolutionToHighResolutionV4>(decoded.updates.getValue(17))
        assertEquals(addition.coordFine, spawned.coordFine)
        assertEquals(addition.id, spawned.id)
        assertEquals(addition.priority, spawned.priority)
        assertEquals(addition.sizeX, spawned.sizeX)
        assertEquals(addition.sizeZ, spawned.sizeZ)
        assertEquals(addition.angle, spawned.angle)
        assertEquals(addition.extendedInfo, spawned.extendedInfo)
        assertContentEquals(payload, reencoder.encode(decoded, base))

        val move = WorldEntityUpdateType.ActiveV3(8, CoordFine(4100, 130, 2050), false, emptyList())
        val update = WorldEntityInfoV6(emptySet(), mapOf(17 to move))
        val movePayload = encoder.encode(update, base)
        val decodedUpdate = assertIs<WorldEntityInfoV6>(decode(prot, movePayload, session))
        val moved = assertIs<WorldEntityUpdateType.ActiveV3>(decodedUpdate.updates.getValue(17))
        assertEquals(move.angle, moved.angle)
        assertEquals(move.coordFine, moved.coordFine)
        assertEquals(move.teleport, moved.teleport)
        assertContentEquals(movePayload, reencoder.encode(decodedUpdate, base))

        // A two-byte X displacement and signed angle must survive the round trip as transmitted.
        val signedStep = byteArrayOf(1, 2, 0x4A, 0, 1, 0, 0x82.toByte(), -1, 0)
        val stepped = assertIs<WorldEntityInfoV6>(decode(prot, signedStep, session))
        val steppedUpdate = assertIs<WorldEntityUpdateType.ActiveV3>(stepped.updates.getValue(17))
        assertEquals(7, steppedUpdate.angle)
        assertEquals(CoordFine(4101, 260, 2050), steppedUpdate.coordFine)
        assertContentEquals(signedStep, reencoder.encode(stepped, base))
    }

    @Test
    fun worldEntityInfoV7() {
        val session = newSession()
        val encoder = WorldEntityInfoV7Encoder()
        val reencoder = WorldEntityInfoV7Encoder()
        val coord = CoordFine(4099, 0, 2050)
        val addition =
            WorldEntityUpdateType.LowResolutionToHighResolutionV4(
                372,
                16,
                8,
                7,
                1,
                coord,
                listOf(SequenceExtendedInfo(321, 4)),
            )
        val spawn = WorldEntityInfoV7(emptySet(), mapOf(17 to addition), listOf(17))
        val prot = GameServerProt.WORLDENTITY_INFO_V7
        val payload = encoder.encode(spawn, base)
        val decoded = assertIs<WorldEntityInfoV7>(decode(prot, payload, session))
        assertEquals(listOf(17), decoded.additionOrder)
        val spawned = assertIs<WorldEntityUpdateType.LowResolutionToHighResolutionV4>(decoded.updates.getValue(17))
        assertEquals(addition.coordFine, spawned.coordFine)
        assertEquals(addition.id, spawned.id)
        assertEquals(addition.priority, spawned.priority)
        assertEquals(addition.sizeX, spawned.sizeX)
        assertEquals(addition.sizeZ, spawned.sizeZ)
        assertEquals(addition.angle, spawned.angle)
        assertEquals(addition.extendedInfo, spawned.extendedInfo)
        assertContentEquals(payload, reencoder.encode(decoded, base))

        val move = WorldEntityUpdateType.ActiveV3(8, CoordFine(4100, 130, 2050), false, emptyList())
        val update = WorldEntityInfoV7(emptySet(), mapOf(17 to move))
        val movePayload = encoder.encode(update, base)
        val decodedUpdate = assertIs<WorldEntityInfoV7>(decode(prot, movePayload, session))
        val moved = assertIs<WorldEntityUpdateType.ActiveV3>(decodedUpdate.updates.getValue(17))
        assertEquals(move.angle, moved.angle)
        assertEquals(move.coordFine, moved.coordFine)
        assertEquals(move.teleport, moved.teleport)
        assertContentEquals(movePayload, reencoder.encode(decodedUpdate, base))

        // A two-byte X displacement and signed angle must survive the round trip as transmitted.
        val signedStep = byteArrayOf(1, 2, 0x4A, 0, 1, 0, 0x82.toByte(), -1, 0)
        val stepped = assertIs<WorldEntityInfoV7>(decode(prot, signedStep, session))
        val steppedUpdate = assertIs<WorldEntityUpdateType.ActiveV3>(stepped.updates.getValue(17))
        assertEquals(7, steppedUpdate.angle)
        assertEquals(CoordFine(4101, 260, 2050), steppedUpdate.coordFine)
        assertContentEquals(signedStep, reencoder.encode(stepped, base))
    }

    private fun roundTripPlayerInfo(extensions: List<ExtendedInfo>) {
        val session = newSession()
        val movement =
            PlayerInfoMovementV2(
                listOf(
                    PlayerInfoMovementV2.HighResolutionUpdate(
                        1,
                        PlayerInfoMovementV2.HighResolutionMovement.Stationary,
                        true,
                    ),
                ),
                emptyList(),
                emptyList(),
                listOf(PlayerInfoMovementV2.Skip(2045)),
            )
        val model = PlayerInfoV2(mapOf(1 to PlayerUpdateType.HighResolutionIdle(extensions)), movement)
        val payload = encoder.encode(GameServerProt.PLAYER_INFO_V2, model)
        val decoded = decode(GameServerProt.PLAYER_INFO_V2, payload, session)
        assertEquals(model, decoded)
        assertContentEquals(payload, encoder.encode(GameServerProt.PLAYER_INFO_V2, decoded))
    }

    private fun roundTripNpcInfo(
        prot: GameServerProt,
        extensions: List<ExtendedInfo>,
    ) {
        val session = newSession()
        val addition =
            NpcInfoMovement.Addition(
                39,
                321,
                true,
                true,
                256,
                3,
                -2,
                null,
                typeIdSize = NpcInfoMovement.TypeIdSize.MEDIUM,
            )
        val model =
            NpcInfo(
                mapOf(39 to NpcUpdateType.LowResolutionToHighResolution(321, 0, 35, 14, 0, 256, true, extensions)),
                NpcInfoMovement(emptyList(), listOf(addition), true),
            )
        val payload = encoder.encode(prot, model)
        val decoded = decode(prot, payload, session)
        assertEquals(model, decoded)
        assertContentEquals(payload, encoder.encode(prot, decoded))
    }

    private fun newSession(): Session {
        val session = Session(1, AttributeMap())
        val playerInfo = PlayerInfoClient(1, huffman)
        playerInfo.gpiInit(PlayerInfoInitBlock(1, base, IntArray(2048)))
        val world =
            session.allocateWorld(
                -1,
                playerInfo,
                NpcInfoClient(cache),
                WorldEntityInfoClient(),
                sizeX = 104,
                sizeZ = 104,
            )
        world.baseX = base.x
        world.baseZ = base.z
        session.setNpcInfoBaseCoord(base)
        return session
    }

    private fun decode(
        prot: GameServerProt,
        payload: ByteArray,
        session: Session,
    ) = Unpooled.wrappedBuffer(payload).let { buffer ->
        try {
            decoder.decode(prot.opcode, JagByteBuf(buffer), session).also { assertEquals(0, buffer.readableBytes()) }
        } finally {
            buffer.release()
        }
    }
}

package net.rsprox.protocol.v223

import io.netty.buffer.Unpooled
import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprox.cache.api.CacheProvider
import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfoMovement
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcUpdateType
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoMovementV2
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoV2
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerUpdateType
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.ChatExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.util.PlayerInfoInitBlock
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.ExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SayExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SequenceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.GenericWorldEntityInfoClient
import net.rsprox.protocol.game.outgoing.model.info.worldentityinfo.WorldEntityInfo
import net.rsprox.protocol.session.AttributeMap
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.session.allocateWorld
import net.rsprox.protocol.session.setNpcInfoBaseCoord
import net.rsprox.protocol.v223.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.v223.game.outgoing.encoder.codec.info.WorldEntityInfoEncoder
import net.rsprox.protocol.v223.game.outgoing.model.info.npcinfo.NpcInfoClient
import net.rsprox.protocol.v223.game.outgoing.model.info.playerinfo.PlayerInfoClient
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class EntityInfoEncoderV223Test {
    private val cache = CacheProvider { error("Test requires no game cache") }
    private val huffman =
        Unpooled.wrappedBuffer(ByteArray(256) { 8 }).let { table ->
            try {
                HuffmanCodec.create(table)
            } finally {
                table.release()
            }
        }
    private val encoder = GamePacketEncoderV223(huffman)
    private val decoder = ServerPacketDecoderServiceV223(huffman, cache)
    private val base = CoordGrid(0, 32, 16)

    @Test
    fun playerInfo() {
        val extensions = listOf(SayExtendedInfo("Player fixture"), SequenceExtendedInfo(321, 4))
        roundTripPlayerInfo(extensions)
    }

    @Test
    fun legacyPlayerChat() {
        roundTripPlayerInfo(listOf(ChatExtendedInfo(0, 0, 2, false, "Legacy chat", null, legacyFormat = true)))
    }

    @TestFactory
    fun npcInfo() =
        listOf(GameServerProt.NPC_INFO_LARGE_V4, GameServerProt.NPC_INFO_SMALL_V4).map { prot ->
            dynamicTest(prot.name) {
                roundTripNpcInfo(prot, listOf(SayExtendedInfo("NPC fixture")))
            }
        }

    @Test
    fun worldEntityInfoV1() {
        val session = newSession()
        val encoder = WorldEntityInfoEncoder()
        val prot = GameServerProt.WORLDENTITY_INFO
        val spawn = packetBytes("00 00 11 02 01 03 02 00 07 01 74")
        val added = assertIs<WorldEntityInfo>(decode(prot, spawn, session))
        assertEquals(listOf(17), added.additionOrder)
        assertContentEquals(spawn, encoder.encode(added, base))

        val step = packetBytes("01 01 03 05 00 0f 01")
        val moved = assertIs<WorldEntityInfo>(decode(prot, step, session))
        assertEquals(listOf(17), moved.retained.map { it.index })
        assertContentEquals(step, encoder.encode(moved, base))
    }

    private fun packetBytes(hex: String): ByteArray = hex.split(' ').map { it.toInt(16).toByte() }.toByteArray()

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
                GenericWorldEntityInfoClient(),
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

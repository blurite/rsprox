package net.rsprox.protocol.v242

import io.netty.buffer.Unpooled
import net.rsprot.buffer.JagByteBuf
import net.rsprot.compression.HuffmanCodec
import net.rsprox.cache.api.CacheProvider
import net.rsprox.protocol.common.CoordGrid
import net.rsprox.protocol.game.outgoing.model.IncomingServerGameMessage
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcInfoMovement
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.NpcUpdateType
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.BodyCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.HeadCustomisationExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.NameChangeExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.customisation.ModelCustomisation
import net.rsprox.protocol.game.outgoing.model.info.npcinfo.extendedinfo.customisation.ResetCustomisation
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoMovementV2
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoV2
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerUpdateType
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.AppearanceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.ChatExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.LegacyChatExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.extendedinfo.NameExtrasExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.util.PlayerInfoInitBlock
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.FaceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.OpaqueEntityInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SayExtendedInfo
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.SequenceExtendedInfo
import net.rsprox.protocol.game.outgoing.model.map.RebuildLoginV2
import net.rsprox.protocol.game.outgoing.model.zone.header.UpdateZonePartialEnclosedV2
import net.rsprox.protocol.game.outgoing.model.zone.payload.LocMerge
import net.rsprox.protocol.session.AttributeMap
import net.rsprox.protocol.session.Session
import net.rsprox.protocol.session.setNpcInfoBaseCoord
import net.rsprox.protocol.v242.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.protocol.v242.game.outgoing.decoder.prot.GameServerProt.NPC_INFO_LARGE_V6
import net.rsprox.protocol.v242.game.outgoing.decoder.prot.GameServerProt.NPC_INFO_SMALL_V6
import net.rsprox.protocol.v242.game.outgoing.decoder.prot.GameServerProt.PLAYER_INFO_V2
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs

internal class EntityInfoEncoderV242Test {
    private val huffman =
        Unpooled.wrappedBuffer(ByteArray(256) { 8 }).let { table ->
            try {
                HuffmanCodec.create(table)
            } finally {
                table.release()
            }
        }
    private val encoder = GamePacketEncoderV242(huffman)
    private val decoder =
        ServerPacketDecoderServiceV242(huffman, CacheProvider { error("No cache needed for these ticks") })

    @Test
    fun `player info retains movement and edits all nested text fields`() {
        val first = hex(PLAYER_FIRST)
        val original = newSession()
        val remapped = newSession()
        val packet = assertIs<PlayerInfoV2>(record(PLAYER_INFO_V2, first, original))
        assertContentEquals(first, encoder.encode(PLAYER_INFO_V2, packet))
        val update = assertIs<PlayerUpdateType.HighResolutionIdle>(packet.updates.getValue(1))
        val editedUpdate =
            update.copy(
                extendedInfo =
                    update.extendedInfo.map { block ->
                        when (block) {
                            is AppearanceExtendedInfo ->
                                block.copy(
                                    name = "Anon",
                                    beforeName = "",
                                    afterName = "",
                                    afterCombatLevel = "",
                                )
                            is ChatExtendedInfo -> block.copy(text = "Short")
                            is SayExtendedInfo -> block.copy(text = "x")
                            is NameExtrasExtendedInfo -> NameExtrasExtendedInfo("", "", "")
                            is LegacyChatExtendedInfo -> LegacyChatExtendedInfo(0, byteArrayOf())
                            else -> block
                        }
                    },
            )
        val changed = packet.copy(updates = mapOf(1 to editedUpdate))
        assertEquals(packet.movement, changed.movement)
        val editedPayload = encoder.encode(PLAYER_INFO_V2, changed)
        assertContentEquals(hex(PLAYER_REWRITTEN), editedPayload)
        val edited = assertIs<PlayerInfoV2>(record(PLAYER_INFO_V2, editedPayload, remapped))
        assertEquals(changed, edited)
        val detail = assertIs<PlayerUpdateType.HighResolutionIdle>(edited.updates.getValue(1)).extendedInfo
        val appearance = detail.filterIsInstance<AppearanceExtendedInfo>().single()
        assertEquals("Anon", appearance.name)
        assertEquals("", appearance.beforeName)
        assertEquals("", appearance.afterName)
        assertEquals("", appearance.afterCombatLevel)
        assertEquals(42, appearance.combatLevel)
        assertEquals(2000, appearance.skillLevel)
        assertContentEquals(intArrayOf(1, 2, 3, 4, 5), appearance.colours)
        assertEquals(
            ChatExtendedInfo(14, 2, 2, true, "Short", byteArrayOf(3, 4)),
            detail.filterIsInstance<ChatExtendedInfo>().single(),
        )
        assertEquals(SayExtendedInfo("x"), detail.filterIsInstance<SayExtendedInfo>().single())
        assertEquals(NameExtrasExtendedInfo("", "", ""), detail.filterIsInstance<NameExtrasExtendedInfo>().single())
        assertEquals(SequenceExtendedInfo(321, 4), detail.filterIsInstance<SequenceExtendedInfo>().single())
        assertEquals(
            LegacyChatExtendedInfo(0, byteArrayOf()),
            detail.filterIsInstance<LegacyChatExtendedInfo>().single(),
        )

        val later = hex("98 7f f4")
        val laterPacket = record(PLAYER_INFO_V2, later, original)
        val laterPayload = encoder.encode(PLAYER_INFO_V2, laterPacket)
        assertContentEquals(later, laterPayload)
        assertEquals(laterPacket, decode(PLAYER_INFO_V2, laterPayload, remapped))
    }

    @TestFactory
    fun npcInfo() =
        listOf(NPC_INFO_SMALL_V6, NPC_INFO_LARGE_V6).map { prot ->
            dynamicTest(prot.name) {
                val original = newSession()
                val remapped = newSession()
                val spawn =
                    if (prot ==
                        NPC_INFO_SMALL_V6
                    ) {
                        "00 00 27 0e c1 41 7e ff ff"
                    } else {
                        "00 00 27 03 b0 50 5f ef ff f0"
                    }
                val facingPayload = hex("$spawn 20 d9")
                val facingPacket = assertIs<NpcInfo>(decode(prot, facingPayload, newSession()))
                val addedNpc = assertIs<NpcUpdateType.LowResolutionToHighResolution>(facingPacket.updates.getValue(39))
                val facing = assertIs<FaceExtendedInfo>(addedNpc.extendedInfo.single())
                assertEquals(FaceExtendedInfo.ResetFaceType, facing.faceType)
                assertEquals(FaceExtendedInfo.WalkType.TurnOnWalk, facing.walkType)
                assertEquals(true, facing.instant)
                assertContentEquals(facingPayload, encoder.encode(prot, facingPacket))

                val ticks =
                    listOf(
                        hex(
                            "$spawn 14 02 46 69 72 73 74 20 6f 76 65 72 68 65 61 64 00 " +
                                "53 79 6e 74 68 65 74 69 63 20 4e 50 43 00",
                        ) to
                            hex("$spawn 14 02 78 00 41 6e 6f 6e 20 4e 50 43 00"),
                        hex("01 b3 ff fe 10 53 65 63 6f 6e 64 20 6f 76 65 72 68 65 61 64 00") to
                            hex("01 b3 ff fe 10 78 00"),
                    )
                val decodedPackets = mutableListOf<NpcInfo>()
                for ((originalBytes, expectedBytes) in ticks) {
                    val packet = assertIs<NpcInfo>(record(prot, originalBytes, original))
                    decodedPackets += packet
                    assertContentEquals(originalBytes, encoder.encode(prot, packet))
                    val update = packet.updates.getValue(39)
                    val editedUpdate =
                        when (update) {
                            is NpcUpdateType.LowResolutionToHighResolution ->
                                update.copy(
                                    extendedInfo = listOf(SayExtendedInfo("x"), NameChangeExtendedInfo("Anon NPC")),
                                )
                            is NpcUpdateType.Active -> update.copy(extendedInfo = listOf(SayExtendedInfo("x")))
                            else -> error("Unexpected NPC movement: $update")
                        }
                    val changed = packet.copy(updates = mapOf(39 to editedUpdate))
                    val changedPayload = encoder.encode(prot, changed)
                    assertContentEquals(expectedBytes, changedPayload)
                    assertEquals(changed, decode(prot, changedPayload, remapped))
                }
                record(prot, hex("01 00"), original)
                for ((index, packet) in decodedPackets.withIndex()) {
                    assertContentEquals(ticks[index].first, encoder.encode(prot, packet))
                }
            }
        }

    @Test
    fun `appearance and name-extra fields can be edited independently`() {
        val packet = assertIs<PlayerInfoV2>(record(PLAYER_INFO_V2, hex(PLAYER_FIRST), newSession()))
        val update = assertIs<PlayerUpdateType.HighResolutionIdle>(packet.updates.getValue(1))
        val blocks =
            update.extendedInfo.map { block ->
                if (block is AppearanceExtendedInfo) block.copy(beforeName = "Example") else block
            }
        val changed = packet.copy(updates = mapOf(1 to update.copy(extendedInfo = blocks)))
        val decoded = record(PLAYER_INFO_V2, encoder.encode(PLAYER_INFO_V2, changed), newSession())
        assertEquals(changed, decoded)
    }

    @Test
    fun `encodes new player movement and fields without an input packet`() {
        val firstPass =
            PlayerInfoMovementV2.HighResolutionUpdate(
                1,
                PlayerInfoMovementV2.HighResolutionMovement.Stationary,
                true,
            )
        val movement =
            PlayerInfoMovementV2(listOf(firstPass), emptyList(), emptyList(), listOf(PlayerInfoMovementV2.Skip(2045)))
        val blocks = listOf(SayExtendedInfo("A"))
        val stationary = PlayerInfoV2(mapOf(1 to PlayerUpdateType.HighResolutionIdle(blocks)), movement)
        val payload = encoder.encode(PLAYER_INFO_V2, stationary)
        assertContentEquals(hex("c0 7f f4 80 41 00"), payload)
        assertEquals(stationary, decode(PLAYER_INFO_V2, payload, newSession()))

        val walk = firstPass.copy(movement = PlayerInfoMovementV2.HighResolutionMovement.Walk(4))
        val walking =
            stationary.copy(
                updates = mapOf(1 to PlayerUpdateType.HighResolutionMovement(CoordGrid(0, 3201, 3200), blocks)),
                movement = movement.copy(activeHighResolution = listOf(walk)),
            )
        val walkingPayload = encoder.encode(PLAYER_INFO_V2, walking)
        assertContentEquals(hex("d8 7f f4 80 41 00"), walkingPayload)
        assertEquals(walking, decode(PLAYER_INFO_V2, walkingPayload, newSession()))

        val skip =
            movement.copy(
                activeHighResolution = listOf(PlayerInfoMovementV2.Skip(0, PlayerInfoMovementV2.SkipSize.SMALL)),
            )
        val skipped = PlayerInfoV2(mapOf(1 to PlayerUpdateType.HighResolutionIdle(emptyList())), skip)
        val skippedPayload = encoder.encode(PLAYER_INFO_V2, skipped)
        assertContentEquals(hex("20 7f f4"), skippedPayload)
        assertEquals(skipped, decode(PLAYER_INFO_V2, skippedPayload, newSession()))
        assertFailsWith<IllegalArgumentException> { encoder.encode(PLAYER_INFO_V2, PlayerInfoV2(stationary.updates)) }
    }

    @Test
    fun `NPC customisations retain their separate wire formats`() {
        val addition =
            NpcInfoMovement.Addition(
                39,
                321,
                true,
                true,
                256,
                3,
                -2,
                7,
                typeIdSize = NpcInfoMovement.TypeIdSize.MEDIUM,
                spawnCycleSize = NpcInfoMovement.SpawnCycleSize.FULL,
            )
        val extensions =
            listOf(
                HeadCustomisationExtendedInfo(ResetCustomisation),
                BodyCustomisationExtendedInfo(
                    ModelCustomisation(listOf(-1), listOf(321), null, true),
                    null,
                    BodyCustomisationExtendedInfo.Format.V3,
                ),
                SayExtendedInfo("NPC"),
                OpaqueEntityInfo(0x40, 0x123456),
                BodyCustomisationExtendedInfo(ResetCustomisation, null, BodyCustomisationExtendedInfo.Format.V2),
                BodyCustomisationExtendedInfo(
                    ModelCustomisation(null, listOf(17), null, false, 65535),
                    BodyCustomisationExtendedInfo.PlayerComposition(1, listOf(513)),
                    BodyCustomisationExtendedInfo.Format.V4,
                ),
            )
        val packet =
            NpcInfo(
                mapOf(39 to NpcUpdateType.LowResolutionToHighResolution(321, 7, 3203, 3198, 0, 256, true, extensions)),
                NpcInfoMovement(emptyList(), listOf(addition), true),
            )
        val payload = encoder.encode(NPC_INFO_SMALL_V6, packet)
        assertContentEquals(
            hex(
                "00 00 27 0e d0 50 78 00 00 00 3f ef ff f0 " +
                    "54 24 31 02 ff 16 01 ff ff ff ff 81 c1 01 4e 50 43 00 12 34 56 ff a4 81 ff 7f 81 11 00 7f 7f 01 02",
            ),
            payload,
        )
        assertEquals(packet, decode(NPC_INFO_SMALL_V6, payload, newSession()))
    }

    @Test
    fun `loc merge fails consistently as a standalone or enclosed payload`() {
        val merge = LocMerge(1, 2, 1, 3, 4, 0, 0, 1, 0, 0, 1, 1)
        assertFalse(encoder.supports(GameServerProt.LOC_MERGE))
        assertFailsWith<UnsupportedOperationException> { encoder.encode(GameServerProt.LOC_MERGE, merge) }
        assertFailsWith<UnsupportedOperationException> {
            encoder.encode(
                GameServerProt.UPDATE_ZONE_PARTIAL_ENCLOSED_V2,
                UpdateZonePartialEnclosedV2(0, 0, 0, listOf(merge)),
            )
        }
    }

    private fun newSession(): Session {
        val session = Session(1, AttributeMap())
        val prot = GameServerProt.REBUILD_NORMAL_V3
        val init = RebuildLoginV2(406, 406, -1, PlayerInfoInitBlock(1, CoordGrid(0, 3200, 3200), IntArray(2048)))
        decode(prot, encoder.encode(prot, init), session)
        session.setNpcInfoBaseCoord(CoordGrid(0, 3200, 3200))
        return session
    }

    private fun record(
        prot: GameServerProt,
        payload: ByteArray,
        session: Session,
    ): IncomingServerGameMessage {
        // Packet slices can start after a length or opcode prefix.
        val buffer = Unpooled.wrappedBuffer(byteArrayOf(42) + payload)
        try {
            buffer.skipBytes(1)
            return assertIs<IncomingServerGameMessage>(decoder.decode(prot.opcode, JagByteBuf(buffer), session)).also {
                assertFalse(buffer.isReadable)
            }
        } finally {
            buffer.release()
        }
    }

    private fun decode(
        prot: GameServerProt,
        payload: ByteArray,
        session: Session,
    ) = Unpooled.wrappedBuffer(payload).let { buffer ->
        try {
            decoder.decode(prot.opcode, JagByteBuf(buffer), session).also { assertFalse(buffer.isReadable) }
        } finally {
            buffer.release()
        }
    }

    private fun hex(text: String): ByteArray =
        text
            .trim()
            .split(Regex("\\s+"))
            .map { it.toInt(16).toByte() }
            .toByteArray()

    private companion object {
        private val PLAYER_FIRST =
            """
            c0 7f f4 f4 48 01 02 03 04 7d 61 62 63 70 72 65 66 69 78 20 42 00 73 75 66 66 69 78 20 42
            00 74 69 74 6c 65 20 42 00 01 41 7c a4 00 ff 02 02 01 00 00 00 00 00 00 00 00 00 00 00 02
            02 00 00 00 00 00 00 00 00 00 00 00 01 02 03 04 05 00 0a 00 0b 00 0c 00 0d 00 0e 00 0f 00
            10 53 79 6e 74 68 65 74 69 63 20 70 6c 61 79 65 72 00 2a 07 d0 00 00 00 70 72 65 66 69 78
            00 73 75 66 66 69 78 00 74 69 74 6c 65 00 00 0e 02 fe 01 ea e5 e7 e1 f3 f3 e5 ed a0 e3 e9
            ec e2 f5 f0 a0 f2 e5 e7 ee ef cc 95 03 04 4f 76 65 72 68 65 61 64 00
            """.trimIndent()
        private val PLAYER_REWRITTEN =
            """
            c0 7f f4 f4 48 00 00 00 00 80 00 00 00 01 41 7c c1 00 ff 02 02 01 00 00 00 00 00 00 00 00
            00 00 00 02 02 00 00 00 00 00 00 00 00 00 00 00 01 02 03 04 05 00 0a 00 0b 00 0c 00 0d 00
            0e 00 0f 00 10 41 6e 6f 6e 00 2a 07 d0 00 00 00 00 00 00 00 0e 02 fe 01 fa f4 f2 ef e8 d3
            85 03 04 78 00
            """.trimIndent()
    }
}

internal val entityInfoEncoderFixtureProts: Set<GameServerProt> =
    setOf(PLAYER_INFO_V2, NPC_INFO_SMALL_V6, NPC_INFO_LARGE_V6)

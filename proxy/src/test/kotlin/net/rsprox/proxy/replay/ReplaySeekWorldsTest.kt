package net.rsprox.proxy.replay

import net.rsprot.protocol.message.IncomingMessage
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerInfoV2
import net.rsprox.protocol.game.outgoing.model.info.playerinfo.PlayerUpdateType
import net.rsprox.protocol.game.outgoing.model.info.shared.extendedinfo.FaceExtendedInfo
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.proxy.binary.BinaryHeader
import net.rsprox.proxy.huffman.HuffmanProvider
import net.rsprox.proxy.plugin.DecoderLoader
import net.rsprox.shared.StreamDirection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReplaySeekWorldsTest {
    @Test
    fun `discards complete child scenes and retains the root selection and shared NPC origin`() {
        val frames = scene()
        val planner = planner(frames)

        assertEquals(setOf(1, 2, 3, 5, 7, 9), planner.plan(0, frames.size, 11))
        assertEquals(setOf(1, 2, 3, 5, 7, 9), planner.plan(1, frames.size, 11))
    }

    @Test
    fun `retains all scene packets when a seek boundary has a live or focused child`() {
        val frames = scene()
        val planner = planner(frames)

        assertNull(planner.plan(0, 9, 0))
        assertNull(planner.plan(0, 10, 0))
        assertNull(planner.plan(2, frames.size, 11))
        assertNull(planner.plan(10, frames.size, 11))
    }

    @Test
    fun `accepts a removal through the shortened world list`() {
        val frames = scene(removal = byteArrayOf(0))
        assertEquals(setOf(1, 2, 3, 5, 7, 9), planner(frames).plan(1, frames.size, 11))
    }

    @Test
    fun `retains the scene when a child receives player updates`() {
        val frames = scene(childPacket = GameServerProt.PLAYER_INFO_V2)
        assertNull(planner(frames).plan(1, frames.size, 11))
    }

    @Test
    fun `retains the scene when the root still depends on the discarded zone header`() {
        val frames = scene()
        assertNull(planner(frames).plan(1, 12, 11))

        val rootZone = frames.last().copy(prot = GameServerProt.LOC_ADD_CHANGE_V4)
        val lateHeader = frames.dropLast(1) + rootZone + frames.last().copy(index = 13)
        assertNull(planner(lateHeader).plan(1, lateHeader.size, 11))
    }

    @Test
    fun `retains the scene when a root actor depends on it or cannot be decoded`() {
        val face =
            FaceExtendedInfo(
                FaceExtendedInfo.EntityFaceType(FaceExtendedInfo.EntityType.WorldEntity, 7, 0),
                FaceExtendedInfo.WalkType.CancelOnWalk,
                instant = false,
            )
        val player = PlayerInfoV2(mapOf(1 to PlayerUpdateType.HighResolutionIdle(listOf(face))))
        val frames = scene()
        assertNull(planner(frames) { player }.plan(1, frames.size, 11))
        assertNull(planner(frames) { null }.plan(1, frames.size, 11))
    }

    private fun scene(
        removal: ByteArray = byteArrayOf(1, 0),
        childPacket: GameServerProt = GameServerProt.UPDATE_ZONE_PARTIAL_ENCLOSED_V2,
    ): List<ReplayFrame> {
        return listOf(
            GameServerProt.REBUILD_NORMAL_V3 to ByteArray(4614),
            GameServerProt.WORLDENTITY_INFO_V7 to byteArrayOf(0, 0, 7, 0, -128, 0, 1, -111, 0),
            GameServerProt.SET_ACTIVE_WORLD_V2 to byteArrayOf(0, 7, 0),
            GameServerProt.REBUILD_WORLDENTITY_V2 to byteArrayOf(),
            GameServerProt.SET_NPC_UPDATE_ORIGIN to byteArrayOf(10, 20),
            childPacket to byteArrayOf(),
            GameServerProt.SET_ACTIVE_WORLD_V2 to byteArrayOf(0, 0, 1),
            GameServerProt.CAM_TARGET_V3 to byteArrayOf(-2, 7, 0, 0, 0),
            GameServerProt.PLAYER_INFO_V2 to byteArrayOf(),
            GameServerProt.WORLDENTITY_INFO_V7 to removal,
            GameServerProt.CAM_TARGET_V3 to byteArrayOf(0, 1, 0, 0, 0),
            GameServerProt.REBUILD_NORMAL_V3 to ByteArray(6),
            GameServerProt.UPDATE_ZONE_PARTIAL_FOLLOWS_V2 to byteArrayOf(0, 0, 0),
        ).mapIndexed { index, (prot, payload) ->
            ReplayFrame(index, index, 0, 0, StreamDirection.SERVER_TO_CLIENT, prot, payload)
        }
    }

    private fun planner(
        frames: List<ReplayFrame>,
        message: (Int) -> IncomingMessage? = { PlayerInfoV2(emptyMap()) },
    ): ReplaySeekWorlds {
        val header =
            BinaryHeader(
                headerVersion = BinaryHeader.HEADER_VERSION,
                revision = 243,
                subRevision = 1,
                clientType = 1,
                platformType = 1,
                timestamp = 0,
                worldId = 301,
                worldFlags = 0,
                worldLocation = 0,
                worldHost = "",
                worldActivity = "",
                localPlayerIndex = 1,
                accountHash = byteArrayOf(),
                clientName = "RuneLite",
                js5MasterIndex = byteArrayOf(),
            )
        return ReplaySeekWorlds(ReplayTimeline(-1, header, frames), decoder, message)
    }

    private companion object {
        private val decoder by lazy {
            HuffmanProvider.load()
            val loader = DecoderLoader()
            loader.load(ReplayCacheProvider, 243)
            loader.getDecoder(243, ReplayCacheProvider)
        }
    }
}

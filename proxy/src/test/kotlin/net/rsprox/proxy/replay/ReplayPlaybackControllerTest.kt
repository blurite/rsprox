package net.rsprox.proxy.replay

import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.proxy.binary.BinaryHeader
import net.rsprox.shared.StreamDirection
import kotlin.test.Test
import kotlin.test.assertEquals

class ReplayPlaybackControllerTest {
    @Test
    fun `seeking across ship updates keeps intermediate root rebuilds and waits for each map`() {
        val emitted = mutableListOf<Int>()
        val controller = controller(byteArrayOf(0, 1), emitted)

        controller.seekToTick(1)
        controller.fastForwardToTick(4, resumeAfter = false)
        assertEquals(listOf(1, 2), emitted)
        assertEquals(ReplayPlaybackState.WAITING_FOR_MAP_BUILD_COMPLETE, controller.snapshot().state)

        controller.mapBuildComplete()
        assertEquals(listOf(1, 2, 4, 5, 6), emitted)
        assertEquals(ReplayPlaybackState.WAITING_FOR_MAP_BUILD_COMPLETE, controller.snapshot().state)

        controller.mapBuildComplete()
        assertEquals(ReplayPlaybackState.PAUSED, controller.snapshot().state)
        assertEquals(4, controller.snapshot().currentTick)
    }

    @Test
    fun `an empty world entity update does not keep obsolete land maps`() {
        val emitted = mutableListOf<Int>()
        val controller = controller(byteArrayOf(0), emitted)

        controller.seekToTick(1)
        controller.fastForwardToTick(4, resumeAfter = false)
        assertEquals(listOf(4, 5, 6), emitted)
        assertEquals(ReplayPlaybackState.WAITING_FOR_MAP_BUILD_COMPLETE, controller.snapshot().state)

        controller.mapBuildComplete()
        assertEquals(ReplayPlaybackState.PAUSED, controller.snapshot().state)
    }

    private fun controller(
        worldEntityPayload: ByteArray,
        emitted: MutableList<Int>,
    ): ReplayPlaybackController {
        val packets =
            listOf(
                0 to GameServerProt.REBUILD_NORMAL_V3,
                1 to GameServerProt.REBUILD_NORMAL_V3,
                1 to GameServerProt.UPDATE_ZONE_FULL_FOLLOWS_V2,
                1 to GameServerProt.SYNTH_SOUND,
                2 to GameServerProt.WORLDENTITY_INFO_V7,
                2 to GameServerProt.CAM_TARGET_V3,
                3 to GameServerProt.REBUILD_NORMAL_V3,
                4 to GameServerProt.SERVER_TICK_END,
            )
        val frames =
            packets.mapIndexed { index, (tick, prot) ->
                val payload = if (prot == GameServerProt.WORLDENTITY_INFO_V7) worldEntityPayload else byteArrayOf()
                ReplayFrame(index, tick, 0, 0, StreamDirection.SERVER_TO_CLIENT, prot, payload)
            }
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
                localPlayerIndex = 0,
                accountHash = byteArrayOf(),
                clientName = "RuneLite",
                js5MasterIndex = byteArrayOf(),
            )
        return ReplayPlaybackController(
            timeline = ReplayTimeline(-1, header, frames),
            scheduler = ReplayScheduler { _, _ -> error("A paused seek should not schedule playback") },
            sink = { emitted += it.index },
        )
    }
}

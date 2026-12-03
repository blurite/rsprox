package net.rsprox.proxy.replay

import io.netty.buffer.ByteBuf
import io.netty.channel.embedded.EmbeddedChannel
import net.rsprox.cache.store.GroupStore
import net.rsprox.proxy.binary.BinaryHeader
import net.rsprox.proxy.huffman.HuffmanProvider
import net.rsprox.proxy.plugin.DecoderLoader
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReplaySessionCloseTest {
    @Test
    fun `closing a replay stops its client even before it logs in`() {
        val released = mutableListOf<String>()
        val session = replaySession(released)
        try {
            assertFalse(session.hasOpenClient())
            assertTrue(session.tryReserveClientLaunch())
            session.ownResource { released += "listener" }
            session.ownLaunchedProcesses(listOf(ProcessHandle.current())) { released += "client" }
            assertTrue(session.hasOpenClient())
            assertFalse(session.hasActiveClient())

            session.close()
            session.close()
            assertFalse(session.hasOpenClient())
            assertFalse(session.tryReserveClientLaunch())
            assertEquals(listOf("client", "listener", "cache", "scheduler"), released)
        } finally {
            session.close()
        }
    }

    @Test
    fun `resources arriving after replay closes are released immediately`() {
        val released = mutableListOf<String>()
        val session = replaySession(released)
        val channel = EmbeddedChannel()
        try {
            session.close()
            assertFailsWith<IllegalStateException> {
                session.ownLaunchedProcesses(listOf(ProcessHandle.current())) { released += "late client" }
            }
            session.attachReconnectClientChannel(channel)
            assertFalse(channel.isOpen)
            assertFalse(session.hasOpenClient())
            assertEquals(listOf("cache", "scheduler", "late client"), released)
        } finally {
            session.close()
            channel.finishAndReleaseAll()
        }
    }

    private fun replaySession(released: MutableList<String>): ReplaySession {
        HuffmanProvider.load()
        val loader = DecoderLoader()
        loader.load(ReplayCacheProvider, 243)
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
                worldHost = "world301.runescape.com",
                worldActivity = "",
                localPlayerIndex = 0,
                accountHash = ByteArray(0),
                clientName = "RuneLite",
                js5MasterIndex = ByteArray(0),
            )
        val cache =
            object : GroupStore, AutoCloseable {
                override fun get(
                    archive: Int,
                    group: Int,
                ): ByteBuf? = null

                override fun close() {
                    released += "cache"
                }
            }
        val scheduler =
            object : ReplayScheduler, AutoCloseable {
                override fun schedule(
                    delayMillis: Long,
                    task: () -> Unit,
                ): ReplayScheduledTask = error("No playback expected")

                override fun close() {
                    released += "scheduler"
                }
            }
        return ReplaySession(
            ReplayTimeline(-1, header, emptyList()),
            loader.getDecoder(243, ReplayCacheProvider),
            cache,
            scheduler,
        )
    }
}

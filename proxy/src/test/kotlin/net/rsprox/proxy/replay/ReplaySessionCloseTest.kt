package net.rsprox.proxy.replay

import io.netty.buffer.ByteBuf
import io.netty.channel.embedded.EmbeddedChannel
import net.rsprot.crypto.cipher.NopStreamCipher
import net.rsprot.crypto.cipher.StreamCipherPair
import net.rsprox.cache.store.GroupStore
import net.rsprox.protocol.v243.game.outgoing.decoder.prot.GameServerProt
import net.rsprox.proxy.attributes.STREAM_CIPHER_PAIR
import net.rsprox.proxy.binary.BinaryHeader
import net.rsprox.proxy.huffman.HuffmanProvider
import net.rsprox.proxy.plugin.DecoderLoader
import net.rsprox.shared.StreamDirection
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

    @Test
    fun `packet collapse can be toggled between seeks on the same connection`() {
        val frames =
            buildList {
                for (tick in 0..2) {
                    for (energy in 1..2) {
                        add(
                            ReplayFrame(
                                size,
                                tick,
                                0,
                                0,
                                StreamDirection.SERVER_TO_CLIENT,
                                GameServerProt.UPDATE_RUNENERGY_V2,
                                byteArrayOf(0, energy.toByte()),
                            ),
                        )
                    }
                    add(
                        ReplayFrame(
                            size,
                            tick,
                            0,
                            0,
                            StreamDirection.SERVER_TO_CLIENT,
                            GameServerProt.SERVER_TICK_END,
                            byteArrayOf(),
                        ),
                    )
                }
            }
        val session = replaySession(mutableListOf(), frames)
        val channel = EmbeddedChannel()
        channel.attr(STREAM_CIPHER_PAIR).set(StreamCipherPair(NopStreamCipher, NopStreamCipher))
        try {
            session.attachReconnectClientChannel(channel)
            assertTrue(session.collapsePacketsDuringSeek)
            session.collapsePacketsDuringSeek = false
            session.controller.fastForwardToTick(1, resumeAfter = false)
            assertEquals(listOf(1, 2), channel.readRunEnergyValues())

            session.collapsePacketsDuringSeek = true
            session.controller.fastForwardToTick(2, resumeAfter = false)
            assertEquals(listOf(2), channel.readRunEnergyValues())
        } finally {
            session.close()
            channel.finishAndReleaseAll()
        }
    }

    @Test
    fun `linked groups end at raw packets and map build barriers`() {
        val npcInfo = GameServerProt.NPC_INFO_LARGE_V6
        val rebuild = GameServerProt.REBUILD_NORMAL_V3
        val tickEnd = GameServerProt.SERVER_TICK_END
        val frames =
            buildList {
                fun addFrame(
                    tick: Int,
                    prot: GameServerProt,
                    payload: ByteArray = byteArrayOf(),
                ) {
                    add(ReplayFrame(size, tick, 0, 0, StreamDirection.SERVER_TO_CLIENT, prot, payload))
                }
                for (id in 1..3) addFrame(0, npcInfo, ByteArray(16_000) { id.toByte() })
                addFrame(0, tickEnd)
                addFrame(1, rebuild)
                addFrame(1, tickEnd)
                addFrame(2, npcInfo, ByteArray(31_000) { 4 })
                for (id in 5..6) addFrame(2, npcInfo, ByteArray(16_000) { id.toByte() })
                addFrame(2, tickEnd)
                addFrame(3, tickEnd)
            }
        val npcBytes = frames[0].replayWireSize()
        val tickBytes = frames[3].replayWireSize()
        val start = GameServerProt.PACKET_GROUP_START
        val headerBytes = frames[0].copy(prot = start, payload = byteArrayOf(0, 0)).replayWireSize()
        val session = replaySession(mutableListOf(), frames)
        val channel = EmbeddedChannel()
        channel.attr(STREAM_CIPHER_PAIR).set(StreamCipherPair(NopStreamCipher, NopStreamCipher))
        try {
            session.linkPacketGroupsDuringSeek = true
            session.attachReconnectClientChannel(channel)
            session.controller.fastForwardToTick(3, resumeAfter = false)

            assertEquals(ReplayPlaybackState.WAITING_FOR_MAP_BUILD_COMPLETE, session.snapshot().state)
            assertEquals(
                listOf(
                    start to npcBytes + headerBytes,
                    npcInfo to 1,
                    start to npcBytes + 2 * headerBytes,
                    npcInfo to 2,
                    start to npcBytes + tickBytes + headerBytes,
                    npcInfo to 3,
                    tickEnd to 0,
                    rebuild to 0,
                    start to tickBytes,
                    tickEnd to 0,
                ),
                channel.readFastForwardPackets(),
            )

            // Turning off optimization before the next seek batch uses ordinary groups again.
            session.collapsePacketsDuringSeek = false
            session.controller.mapBuildComplete()
            assertEquals(ReplayPlaybackState.PAUSED, session.snapshot().state)
            assertEquals(
                listOf(
                    npcInfo to 4,
                    start to npcBytes,
                    npcInfo to 5,
                    start to npcBytes + tickBytes,
                    npcInfo to 6,
                    tickEnd to 0,
                ),
                channel.readFastForwardPackets(),
            )
        } finally {
            session.close()
            channel.finishAndReleaseAll()
        }
    }

    private fun EmbeddedChannel.readFastForwardPackets(): List<Pair<GameServerProt, Int>> {
        return buildList {
            while (true) {
                val packet = readOutbound<ByteBuf>() ?: break
                try {
                    val first = packet.readUnsignedByte().toInt()
                    val opcode =
                        if (first <
                            0x80
                        ) {
                            first
                        } else {
                            ((first and 0x7f) shl 8) or packet.readUnsignedByte().toInt()
                        }
                    val prot = GameServerProt.entries.single { it.opcode == opcode }
                    val value =
                        when (prot) {
                            GameServerProt.PACKET_GROUP_START -> packet.readUnsignedShort()
                            GameServerProt.NPC_INFO_LARGE_V6 -> {
                                assertEquals(packet.readableBytes() - Short.SIZE_BYTES, packet.readUnsignedShort())
                                packet.readUnsignedByte().toInt()
                            }
                            else -> 0
                        }
                    add(prot to value)
                } finally {
                    packet.release()
                }
            }
        }
    }

    private fun EmbeddedChannel.readRunEnergyValues(): List<Int> {
        return buildList {
            while (true) {
                val packet = readOutbound<ByteBuf>() ?: break
                try {
                    if (packet.readUnsignedByte().toInt() == GameServerProt.UPDATE_RUNENERGY_V2.opcode) {
                        add(packet.readUnsignedShort())
                    }
                } finally {
                    packet.release()
                }
            }
        }
    }

    private fun replaySession(
        released: MutableList<String>,
        frames: List<ReplayFrame> = emptyList(),
    ): ReplaySession {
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
            ReplayTimeline(-1, header, frames),
            loader.getDecoder(243, ReplayCacheProvider),
            cache,
            scheduler,
        )
    }
}

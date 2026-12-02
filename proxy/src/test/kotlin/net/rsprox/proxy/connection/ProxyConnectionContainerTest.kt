package net.rsprox.proxy.connection

import io.netty.buffer.ByteBuf
import io.netty.buffer.Unpooled
import io.netty.channel.embedded.EmbeddedChannel
import net.rsprot.crypto.xtea.XteaKey
import net.rsprox.proxy.binary.BinaryBlob
import net.rsprox.proxy.binary.BinaryHeader
import net.rsprox.proxy.binary.BinaryStream
import net.rsprox.proxy.filters.DefaultPropertyFilterSetStore
import net.rsprox.proxy.settings.DefaultSettingSetStore
import net.rsprox.proxy.target.ProxyTargetConfig
import net.rsprox.proxy.util.NopSessionMonitor
import net.rsprox.proxy.worlds.World
import net.rsprox.shared.SessionMonitor
import net.rsprox.shared.StreamDirection
import java.nio.file.Path
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class ProxyConnectionContainerTest {
    private val buffers = mutableListOf<ByteBuf>()
    private val channels = mutableListOf<EmbeddedChannel>()
    private val container = ProxyConnectionContainer()
    private val firstKey = XteaKey(1, 2, 3, 4)
    private val secondKey = XteaKey(5, 6, 7, 8)
    private val thirdKey = XteaKey(9, 10, 11, 12)

    @AfterTest
    fun releaseResources() {
        channels.forEach { it.finishAndReleaseAll() }
        buffers.forEach { it.release() }
    }

    @Test
    fun `a fresh login retires the old recording before the reconnect timeout`() {
        val firstServer = channel()
        val first = newRecording(firstServer)
        container.addConnection(PORT, channel(), firstServer, first, firstKey)
        container.disconnect(PORT, firstServer)

        val secondServer = channel()
        val second = newRecording(secondServer)
        container.addConnection(PORT, channel(), secondServer, second, secondKey)
        container.disconnect(PORT, secondServer)

        val client = channel()
        val server = channel()
        assertNull(container.reconnect(PORT, client, server, firstKey, thirdKey, loginHeader()))
        assertSame(second, container.reconnect(PORT, client, server, XteaKey(5, 6, 7, 8), thirdKey, loginHeader()))
        assertSame(second, container.listConnections().single().blob)
        assertSame(server, container.listConnections().single().serverChannel)
    }

    @Test
    fun `reconnect checks the world and revision and rotates the key`() {
        val initialServer = channel()
        val blob = newRecording(initialServer)
        container.addConnection(PORT, channel(), initialServer, blob, firstKey)

        val client = channel()
        val server = channel()
        assertNull(container.reconnect(PORT, client, server, firstKey, secondKey, loginHeader(worldId = 302)))
        assertNull(container.reconnect(PORT, client, server, firstKey, secondKey, loginHeader(subRevision = 2)))
        assertSame(blob, container.reconnect(PORT, client, server, firstKey, secondKey, loginHeader()))

        val nextClient = channel()
        val nextServer = channel()
        assertNull(container.reconnect(PORT, nextClient, nextServer, firstKey, thirdKey, loginHeader()))
        assertSame(blob, container.reconnect(PORT, nextClient, nextServer, secondKey, thirdKey, loginHeader()))
    }

    @Test
    fun `late callbacks and packets from the old channel leave the resumed recording open`() {
        var logouts = 0
        val monitor =
            object : SessionMonitor<BinaryHeader> by NopSessionMonitor {
                override fun onLogout(header: BinaryHeader) {
                    logouts++
                }
            }
        val initialServer = channel()
        val blob = newRecording(initialServer, monitor)
        container.addConnection(PORT, channel(), initialServer, blob, firstKey)
        val server = channel()
        assertSame(blob, container.reconnect(PORT, channel(), server, firstKey, secondKey, loginHeader()))
        assertEquals(1, logouts)

        container.disconnect(PORT, initialServer)
        val stale = Unpooled.buffer().writeByte(0)
        blob.append(StreamDirection.SERVER_TO_CLIENT, stale, initialServer)
        assertEquals(1, logouts)
        assertEquals(0, stale.refCnt())
        assertTrue(blob.stream.isEmpty())

        blob.append(StreamDirection.SERVER_TO_CLIENT, Unpooled.buffer().writeByte(0), server)
        assertFalse(blob.stream.isEmpty())
    }

    private fun channel(): EmbeddedChannel = EmbeddedChannel().also(channels::add)

    private fun newRecording(
        server: EmbeddedChannel,
        monitor: SessionMonitor<BinaryHeader> = NopSessionMonitor,
    ): BinaryBlob =
        BinaryBlob(
            loginHeader()
                .headerVersion(BinaryHeader.HEADER_VERSION)
                .clientType(1)
                .platformType(0)
                .timestamp(0L)
                .localPlayerIndex(1)
                .accountHash(ByteArray(0))
                .clientName("Test client")
                .js5MasterIndex(ByteArray(0))
                .build(),
            BinaryStream(Unpooled.buffer().also(buffers::add), System.nanoTime()),
            0,
            monitor,
            DefaultPropertyFilterSetStore(Path.of("unused")),
            DefaultSettingSetStore(Path.of("unused")),
            false,
        ).also { it.setServerChannel(server) }

    private fun loginHeader(
        worldId: Int = 301,
        subRevision: Int = 1,
    ): BinaryHeader.Builder =
        BinaryHeader
            .Builder()
            .revision(243)
            .subRevision(subRevision)
            .world(World(TARGET, worldId, 0, 0, 0, "world$worldId.example.test", ""))

    private companion object {
        private const val PORT = 43594
        private val TARGET = ProxyTargetConfig(0, "Test", "https://example.test", null, 0, null, null, null, null, null)
    }
}

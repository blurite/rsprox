package net.rsprox.proxy.connection

import io.netty.channel.Channel
import net.rsprot.crypto.xtea.XteaKey
import net.rsprox.proxy.binary.BinaryBlob
import net.rsprox.proxy.binary.BinaryHeader
import net.rsprox.proxy.unix.UnixSocketConnection
import net.rsprox.shared.SessionMonitor
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeSource

public class ProxyConnectionContainer {
    private val connections: ConcurrentHashMap<Int, ProxyConnection> = ConcurrentHashMap()
    private val sessionMonitors: MutableMap<Int, SessionMonitor<BinaryHeader>> = mutableMapOf()
    private val cleanupExecutor = Executors.newSingleThreadScheduledExecutor()
    private val unixConnections: MutableMap<Int, UnixSocketConnection> = ConcurrentHashMap()

    internal fun addConnection(
        port: Int,
        clientChannel: Channel,
        serverChannel: Channel,
        blob: BinaryBlob,
        sessionKey: XteaKey,
    ) {
        val previous = connections.put(port, ProxyConnection(clientChannel, serverChannel, blob, sessionKey)) ?: return
        try {
            previous.blob.close()
        } finally {
            previous.blob.shutdown()
            previous.clientChannel.close()
            previous.serverChannel.close()
        }
    }

    internal fun reconnect(
        port: Int,
        clientChannel: Channel,
        serverChannel: Channel,
        previousKey: XteaKey,
        sessionKey: XteaKey,
        loginHeader: BinaryHeader.Builder,
    ): BinaryBlob? {
        var previous: ProxyConnection? = null
        connections.computeIfPresent(port) { _, connection ->
            val disconnectedAt = connection.disconnectedAt
            if (connection.sessionKey != previousKey ||
                !loginHeader.matchesGame(connection.blob.header) ||
                (disconnectedAt != null && disconnectedAt.elapsedNow() >= RECONNECT_TIMEOUT)
            ) {
                return@computeIfPresent connection
            }
            connection.blob.reopen(serverChannel)
            previous = connection
            ProxyConnection(clientChannel, serverChannel, connection.blob, sessionKey)
        }
        return previous?.let { connection ->
            connection.clientChannel.close()
            connection.serverChannel.close()
            connection.blob
        }
    }

    public fun addUnixConnection(
        httpPort: Int,
        connection: UnixSocketConnection,
    ) {
        val old = unixConnections.put(httpPort, connection)
        check(old == null) {
            "Overlapping unix connection: $httpPort, $connection, $old"
        }
    }

    public fun removeUnixConnection(connection: UnixSocketConnection) {
        unixConnections.entries.removeIf { (_, con) ->
            con === connection
        }
    }

    public fun getUnixConnectionOrNull(httpPort: Int): UnixSocketConnection? {
        return unixConnections[httpPort]
    }

    internal fun disconnect(
        port: Int,
        serverChannel: Channel,
    ) {
        connections.computeIfPresent(port) { _, connection ->
            if (connection.serverChannel !== serverChannel || connection.disconnectedAt != null) {
                return@computeIfPresent connection
            }
            connection.disconnectedAt = TimeSource.Monotonic.markNow()
            cleanupExecutor.schedule(
                {
                    if (connections.remove(port, connection)) {
                        connection.blob.shutdown()
                    }
                },
                RECONNECT_TIMEOUT.inWholeSeconds,
                TimeUnit.SECONDS,
            )
            connection.blob.close()
            connection
        }
    }

    internal fun addSessionMonitor(
        port: Int,
        sessionMonitor: SessionMonitor<BinaryHeader>,
    ) {
        val old = this.sessionMonitors.put(port, sessionMonitor)
        check(old == null) {
            "Overwriting existing session monitor on port $port: $old"
        }
    }

    internal fun removeSessionMonitor(port: Int) {
        this.sessionMonitors.remove(port)
    }

    public fun getSessionMonitor(port: Int): SessionMonitor<BinaryHeader> {
        return this.sessionMonitors[port]
            ?: throw IllegalArgumentException("Session monitor not set for port $port")
    }

    public fun listConnections(): List<ProxyConnection> = connections.values.toList()

    private companion object {
        private val RECONNECT_TIMEOUT = 1.minutes
    }
}

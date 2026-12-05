package net.rsprox.proxy.observer

import io.netty.buffer.Unpooled
import io.netty.channel.ChannelHandlerContext
import io.netty.channel.SimpleChannelInboundHandler
import io.netty.channel.embedded.EmbeddedChannel
import net.rsprot.crypto.cipher.StreamCipher
import net.rsprot.crypto.cipher.StreamCipherPair
import net.rsprox.proxy.attributes.STREAM_CIPHER_PAIR
import net.rsprox.proxy.binary.BinaryBlob
import net.rsprox.proxy.binary.BinaryHeader
import net.rsprox.proxy.binary.BinaryStream
import net.rsprox.proxy.client.ClientGenericDecoder
import net.rsprox.proxy.client.ClientPacket
import net.rsprox.proxy.plugin.DecoderLoader
import net.rsprox.proxy.recording.PacketSanitizer
import net.rsprox.proxy.server.ServerGenericDecoder
import net.rsprox.proxy.server.ServerPacket
import net.rsprox.shared.SessionMonitor
import net.rsprox.shared.StreamDirection
import net.rsprox.shared.filters.PropertyFilterSetStore
import net.rsprox.shared.settings.SettingSetStore
import java.util.UUID

/** Owns decoding and recording for one connection, independently of the native debugger. */
internal class ObservedSession(
    header: BinaryHeader,
    clientCipher: StreamCipher,
    serverCipher: StreamCipher,
    private val cacheLease: ObservedCacheStore.Lease,
    decoderLoader: DecoderLoader,
    monitor: SessionMonitor<BinaryHeader>,
    filters: PropertyFilterSetStore,
    settings: SettingSetStore,
    writeIntervalSeconds: Int,
    reconnectInitialization: ByteArray? = null,
    userId: Long? = null,
    userHash: Long? = null,
    onFailure: (Throwable) -> Unit = {},
) : AutoCloseable {
    private val cache = cacheLease.cache
    private val boundMonitor = monitor.forSession(header)
    private val storage = Unpooled.buffer()
    private val blob =
        BinaryBlob(
            header,
            BinaryStream(storage, System.nanoTime()),
            writeIntervalSeconds,
            boundMonitor,
            filters,
            settings,
            false,
            recordingFileName = header.fileName().removeSuffix(".bin") + "-${UUID.randomUUID()}.bin",
        )
    private val sanitizer = PacketSanitizer()
    private val client = EmbeddedChannel()
    private val server = EmbeddedChannel()
    private var closed = false

    init {
        try {
            boundMonitor.onLogin(header)
            if (userId != null && userHash != null) boundMonitor.onUserInformationUpdate(userId, userHash)
            blob.hookLiveTranscriber(
                cache.provider,
                decoderLoader,
                "Old School RuneScape",
                maximumPendingBytes =
                    8 * 1024 * 1024,
                onFailure = onFailure,
            )
            blob.liveCache()
            val decoder = decoderLoader.getDecoder(header.revision, cache.provider)
            if (reconnectInitialization != null) {
                val packet =
                    ServerPacket(
                        decoder.gameServerProtProvider[0xFF],
                        0,
                        0,
                        Unpooled.wrappedBuffer(reconnectInitialization),
                    )
                try {
                    blob.append(StreamDirection.SERVER_TO_CLIENT, packet.encode(server.alloc(), mod = false))
                } finally {
                    packet.payload.release()
                }
            }
            server.attr(STREAM_CIPHER_PAIR).set(StreamCipherPair(clientCipher, serverCipher))
            client.pipeline().addLast(ClientGenericDecoder(clientCipher, decoder.gameClientProtProvider))
            client.pipeline().addLast(
                object : SimpleChannelInboundHandler<ClientPacket<*>>() {
                    override fun channelRead0(
                        ctx: ChannelHandlerContext,
                        msg: ClientPacket<*>,
                    ) {
                        try {
                            sanitizer.sanitizeClient(client, msg, header.revision)
                            blob.append(StreamDirection.CLIENT_TO_SERVER, msg.encode(ctx.alloc(), mod = false))
                        } finally {
                            msg.payload.release()
                        }
                    }
                },
            )
            server.pipeline().addLast(ServerGenericDecoder(serverCipher, decoder.gameServerProtProvider))
            server.pipeline().addLast(
                object : SimpleChannelInboundHandler<ServerPacket<*>>() {
                    override fun channelRead0(
                        ctx: ChannelHandlerContext,
                        msg: ServerPacket<*>,
                    ) {
                        try {
                            sanitizer.sanitizeServer(server, client, msg, header.revision)
                            blob.append(StreamDirection.SERVER_TO_CLIENT, msg.encode(ctx.alloc(), mod = false))
                        } finally {
                            msg.payload.release()
                        }
                    }
                },
            )
        } catch (error: Exception) {
            close()
            throw error
        }
    }

    fun accept(
        direction: StreamDirection,
        bytes: ByteArray,
    ) {
        check(!closed)
        if (bytes.isEmpty()) return
        val channel = if (direction == StreamDirection.CLIENT_TO_SERVER) client else server
        channel.writeInbound(Unpooled.wrappedBuffer(bytes))
        channel.checkException()
    }

    override fun close() {
        if (closed) return
        closed = true
        try {
            try {
                client.finishAndReleaseAll()
            } finally {
                server.finishAndReleaseAll()
            }
        } finally {
            try {
                blob.close()
            } finally {
                try {
                    blob.shutdown()
                } finally {
                    try {
                        blob.flush(cacheLease::close)
                    } finally {
                        storage.release()
                    }
                }
            }
        }
    }
}

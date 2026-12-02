package net.rsprox.proxy.server

import com.github.michaelbull.logging.InlineLogger
import io.netty.buffer.ByteBuf
import io.netty.buffer.Unpooled
import io.netty.channel.Channel
import io.netty.channel.ChannelFuture
import io.netty.channel.ChannelFutureListener
import io.netty.channel.ChannelHandlerContext
import io.netty.handler.codec.ByteToMessageDecoder
import net.rsprot.buffer.JagByteBuf
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprot.crypto.xtea.XteaKey
import net.rsprox.cache.api.CacheProvider
import net.rsprox.proxy.attributes.BINARY_BLOB
import net.rsprox.proxy.attributes.BINARY_HEADER_BUILDER
import net.rsprox.proxy.attributes.PREVIOUS_SESSION_KEY
import net.rsprox.proxy.attributes.SESSION_ENCODE_SEED
import net.rsprox.proxy.binary.BinaryBlob
import net.rsprox.proxy.binary.BinaryStream
import net.rsprox.proxy.binary.isOldSchoolRuneScape
import net.rsprox.proxy.channel.getAndDropEncodeSeed
import net.rsprox.proxy.channel.getBinaryHeaderBuilder
import net.rsprox.proxy.channel.getClientToServerStreamCipher
import net.rsprox.proxy.channel.getPort
import net.rsprox.proxy.channel.getServerToClientStreamCipher
import net.rsprox.proxy.channel.remove
import net.rsprox.proxy.channel.replace
import net.rsprox.proxy.client.ClientGameHandler
import net.rsprox.proxy.client.ClientGenericDecoder
import net.rsprox.proxy.client.ClientLoginHandler
import net.rsprox.proxy.client.ClientRelayHandler
import net.rsprox.proxy.config.LATEST_SUPPORTED_PLUGIN
import net.rsprox.proxy.connection.ProxyConnectionContainer
import net.rsprox.proxy.plugin.DecoderLoader
import net.rsprox.proxy.server.prot.LoginServerProt
import net.rsprox.proxy.target.ProxyTarget
import net.rsprox.proxy.util.UserUid
import net.rsprox.shared.StreamDirection
import net.rsprox.shared.filters.PropertyFilterSetStore
import net.rsprox.shared.settings.SettingSetStore

public class ServerGameLoginDecoder(
    private val clientChannel: Channel,
    private val binaryWriteInterval: Int,
    private val target: ProxyTarget,
    private val decoderLoader: DecoderLoader,
    private val connections: ProxyConnectionContainer,
    private val filters: PropertyFilterSetStore,
    private val settings: SettingSetStore,
) : ByteToMessageDecoder() {
    private enum class State {
        AWAITING_GAME_CONNECTION_REPLY,
        AWAITING_SESSION_ID,
        AWAITING_LOGIN_RESPONSE,
        LOGIN_OK_READ_DATA_LENGTH,
        LOGIN_OK_READ_DATA,
        POW_READ_LENGTH,
        POW_READ,
        DISALLOWED_READ_LENGTH,
        DISALLOWED_READ,
        TOKENS_READ_LENGTH,
        TOKENS_READ,
        RECONNECT_OK_READ_DATA_LENGTH,
        RECONNECT_OK_READ_DATA,
    }

    private var state: State = State.AWAITING_GAME_CONNECTION_REPLY
    private var stateValue: Int = -1

    override fun decode(
        ctx: ChannelHandlerContext,
        inputNettyBuf: ByteBuf,
        out: MutableList<Any>,
    ) {
        val input = inputNettyBuf.toJagByteBuf()
        if (state == State.AWAITING_GAME_CONNECTION_REPLY) {
            val response = input.g1()
            val future =
                writeToClient {
                    p1(response)
                }
            if (response != 0) {
                future.addListener(ChannelFutureListener.CLOSE)
                ctx.close()
                return
            }
            state = State.AWAITING_SESSION_ID
        }
        if (state == State.AWAITING_SESSION_ID) {
            if (!input.isReadable(8)) {
                return
            }
            val sessionId = input.g8()
            writeToClient {
                p8(sessionId)
            }
            this.stateValue = -1
            state = State.AWAITING_LOGIN_RESPONSE
        }
        if (state == State.AWAITING_LOGIN_RESPONSE) {
            if (this.stateValue == -1) {
                if (!input.isReadable) {
                    return
                }
                val responseCode = input.g1()
                writeToClient {
                    p1(responseCode)
                }
                this.stateValue = responseCode
            }
            when (this.stateValue) {
                61 -> {
                    if (!input.isReadable) {
                        return
                    }
                    val value = input.g1()
                    writeToClient {
                        p1(value)
                    }
                    this.stateValue = -1
                    return
                }
                2 -> {
                    // Beta does have different handling in the client, but it doesn't impact this section
                    // That entire procedure just flows through the JS5 channel, eventually jumps back to login
                    state = State.LOGIN_OK_READ_DATA_LENGTH
                }
                15 -> {
                    state = State.RECONNECT_OK_READ_DATA_LENGTH
                }
                64 -> {
                    state = State.TOKENS_READ_LENGTH
                }
                23 -> {
                    throw IllegalStateException("Client disconnected (23)")
                }
                29 -> {
                    state = State.DISALLOWED_READ_LENGTH
                }
                69 -> {
                    state = State.POW_READ_LENGTH
                }
                56, 57 -> {
                    // 2FA stuff, a new connection is made once it is entered anyway
                    ctx.close()
                    return
                }
                3 -> {
                    // Invalid username or password
                    ctx.close()
                    return
                }
                else -> {
                    val prot =
                        LoginServerProt.entries.firstOrNull { it.opcode == this.stateValue }
                            ?: throw IllegalStateException("Client disconnected (opcode: ${this.stateValue})")
                    logger.warn {
                        "Login failed with response code: $prot (opcode ${this.stateValue})"
                    }
                    clientChannel.close()
                    ctx.close().await()
                    return
                }
            }
        }
        if (state == State.TOKENS_READ_LENGTH) {
            if (!input.isReadable) return
            stateValue = input.g1()
            writeToClient {
                p1(stateValue)
            }
            state = State.TOKENS_READ
        }
        if (state == State.TOKENS_READ) {
            if (!input.isReadable(stateValue)) return
            val data = ByteArray(stateValue)
            input.gdata(data)
            // Read 'stateValue' number of cipher values
            val cipher = ctx.channel().getServerToClientStreamCipher()
            for (i in 0..<stateValue) {
                cipher.nextInt()
            }
            writeToClient {
                pdata(data)
            }
            state = State.AWAITING_LOGIN_RESPONSE
            stateValue = -1
        }
        if (state == State.DISALLOWED_READ_LENGTH) {
            if (!input.isReadable(2)) return
            stateValue = input.g2()
            writeToClient {
                p2(stateValue)
            }
            state = State.DISALLOWED_READ
        }
        if (state == State.DISALLOWED_READ) {
            if (!input.isReadable(stateValue)) return
            val mes1 = input.gjstr()
            val mes2 = input.gjstr()
            val mes3 = input.gjstr()
            writeToClient {
                pjstr(mes1)
                pjstr(mes2)
                pjstr(mes3)
            }.addListener(ChannelFutureListener.CLOSE)
                .await()
            return
        }
        if (state == State.POW_READ_LENGTH) {
            if (!input.isReadable(2)) return
            stateValue = input.g2()
            writeToClient {
                p2(stateValue)
            }
            state = State.POW_READ
        }
        if (state == State.POW_READ) {
            if (!input.isReadable(stateValue)) return
            val challenge = ByteArray(stateValue)
            input.gdata(challenge)
            writeToClient {
                pdata(challenge)
            }
            state = State.AWAITING_LOGIN_RESPONSE
            stateValue = -1
        }
        if (state == State.LOGIN_OK_READ_DATA_LENGTH) {
            if (!input.isReadable) return
            stateValue = input.g1()
            writeToClient {
                p1(stateValue)
            }
            if (stateValue != 37) {
                throw IllegalStateException("Invalid ok login data size: $stateValue")
            }
            state = State.LOGIN_OK_READ_DATA
        }
        if (state == State.RECONNECT_OK_READ_DATA_LENGTH) {
            if (!input.isReadable(2)) return
            this.stateValue = input.g2()
            writeToClient {
                p2(stateValue)
            }
            state = State.RECONNECT_OK_READ_DATA
        }
        if (state == State.RECONNECT_OK_READ_DATA) {
            if (!input.isReadable(this.stateValue)) return
            val port = clientChannel.getPort()
            val serverChannel = ctx.channel()
            val previousKey = clientChannel.attr(PREVIOUS_SESSION_KEY).getAndSet(null)
            val seed = clientChannel.attr(SESSION_ENCODE_SEED).getAndSet(null)
            val blob =
                if (previousKey != null && seed != null) {
                    connections.reconnect(
                        port,
                        clientChannel,
                        serverChannel,
                        previousKey,
                        XteaKey(seed),
                        clientChannel.getBinaryHeaderBuilder(),
                    )
                } else {
                    null
                }
            serverChannel.attr(BINARY_HEADER_BUILDER).set(null)
            clientChannel.attr(BINARY_HEADER_BUILDER).set(null)
            if (blob == null) {
                logger.warn { "Recording could not be resumed on port $port. Relaying the game connection." }
                val clientPipeline = clientChannel.pipeline()
                if (clientPipeline.get(ClientLoginHandler::class.java) != null) {
                    clientPipeline.remove<ClientGenericDecoder<*>>()
                    clientPipeline.replace<ClientLoginHandler>(ClientRelayHandler(serverChannel))
                }
                clientChannel.writeAndFlush(input.buffer.readRetainedSlice(stateValue))
                ctx.pipeline().remove<ServerGameLoginDecoder>()
                return
            }
            serverChannel.attr(BINARY_BLOB).set(blob)
            clientChannel.attr(BINARY_BLOB).set(blob)

            val payload = input.buffer.readBytes(this.stateValue)
            val cache: CacheProvider
            try {
                writeToClient {
                    buffer.writeBytes(payload, payload.readerIndex(), payload.readableBytes())
                }
                cache = blob.liveCache()
                val prot =
                    decoderLoader
                        .getDecoder(
                            target.revisionNum(clientChannel),
                            cache,
                        ).gameServerProtProvider[0xFF]
                val packet = ServerPacket(prot, 0, 0, payload)
                blob.append(
                    StreamDirection.SERVER_TO_CLIENT,
                    packet.encode(ctx.alloc(), mod = false),
                    serverChannel,
                )
            } finally {
                payload.release()
            }
            val pipeline = ctx.pipeline()
            pipeline.replace<ServerGameLoginDecoder>(
                ServerGenericDecoder(
                    serverChannel.getServerToClientStreamCipher(),
                    decoderLoader.getDecoder(target.revisionNum(clientChannel), cache).gameServerProtProvider,
                ),
            )
            pipeline.replace<ServerRelayHandler>(ServerGameHandler(clientChannel, target.worldListProvider))
            switchClientToGameDecoding(ctx, cache)
        }
        if (state == State.LOGIN_OK_READ_DATA) {
            if (!input.isReadable(stateValue)) {
                return
            }
            val authenticator = input.g1()
            val encryptedAuthenticatorCode = input.g4()
            if (authenticator == 1) {
                val cipher = ctx.channel().getServerToClientStreamCipher()
                // Increment the cipher by 4 values, as each of the auth code bytes is encrypted
                for (i in 0..<4) {
                    cipher.nextInt()
                }
            }
            val staffModLevel = input.g1()
            val playerMod = input.gboolean()
            val localPlayerIndex = input.g2()
            val members = input.gboolean()
            val accountHash = input.g8()
            val userId = input.g8()
            val userHash = input.g8()
            val userUid = UserUid(userId, userHash)
            val builder = ctx.channel().getBinaryHeaderBuilder()
            builder.localPlayerIndex(localPlayerIndex)
            builder.accountHash(userUid.hash)
            val timestamp = System.currentTimeMillis()
            builder.timestamp(timestamp)
            val nanoTimestamp = System.nanoTime()
            val header = builder.build()
            val stream = BinaryStream(Unpooled.buffer(1_000_000), nanoTimestamp)
            val encodeSeed = clientChannel.getAndDropEncodeSeed()
            clientChannel.attr(PREVIOUS_SESSION_KEY).set(null)
            val key = XteaKey(encodeSeed)
            val port = clientChannel.getPort()
            val sessionMonitor = connections.getSessionMonitor(port).forSession(header)
            sessionMonitor.onLogin(header)
            sessionMonitor.onUserInformationUpdate(userId, userHash)
            val blob =
                BinaryBlob(
                    header,
                    stream,
                    binaryWriteInterval,
                    sessionMonitor,
                    filters,
                    settings,
                    header.isOldSchoolRuneScape(),
                )
            blob.setServerChannel(ctx.channel())
            if (LATEST_SUPPORTED_PLUGIN >= target.revisionNum(clientChannel)) {
                val connection = connections.getUnixConnectionOrNull(target.httpPort)
                blob.hookLiveTranscriber(key, decoderLoader, target.config.binaryFolder, connection)
            }
            val serverChannel = ctx.channel()
            connections.addConnection(
                port,
                clientChannel,
                serverChannel,
                blob,
                key,
            )
            // Remove the binary header builder, nothing should be trying to update it from here on out
            serverChannel.attr(BINARY_HEADER_BUILDER).set(null)
            clientChannel.attr(BINARY_HEADER_BUILDER).set(null)
            // Set the binary blob in place, this will periodically flush & save on disk
            serverChannel.attr(BINARY_BLOB).set(blob)
            clientChannel.attr(BINARY_BLOB).set(blob)
            writeToClient {
                p1(authenticator)
                p4(encryptedAuthenticatorCode)
                p1(staffModLevel)
                pboolean(playerMod)
                p2(localPlayerIndex)
                pboolean(members)
                p8(accountHash)
                p8(userId)
                p8(userHash)
            }
            val cache = blob.liveCache()
            val pipeline = ctx.pipeline()
            pipeline.replace<ServerGameLoginDecoder>(
                ServerGenericDecoder(
                    serverChannel.getServerToClientStreamCipher(),
                    decoderLoader
                        .getDecoder(
                            target.revisionNum(clientChannel),
                            cache,
                        ).gameServerProtProvider,
                ),
            )
            pipeline.replace<ServerRelayHandler>(ServerGameHandler(clientChannel, target.worldListProvider))
            switchClientToGameDecoding(ctx, cache)
        }
    }

    private fun switchClientToGameDecoding(
        ctx: ChannelHandlerContext,
        cache: CacheProvider,
    ) {
        val cipher = ctx.channel().getClientToServerStreamCipher()
        val clientPipeline = clientChannel.pipeline()
        clientPipeline.remove<ClientRelayHandler>()
        clientPipeline.addLast(
            ClientGenericDecoder(
                cipher,
                decoderLoader.getDecoder(target.revisionNum(clientChannel), cache).gameClientProtProvider,
            ),
        )
        clientPipeline.addLast(ClientGameHandler(ctx.channel()))
    }

    private inline fun writeToClient(function: JagByteBuf.() -> Unit): ChannelFuture {
        val buffer = clientChannel.alloc().buffer().toJagByteBuf()
        function(buffer)
        return clientChannel.writeAndFlush(buffer.buffer)
    }

    private companion object {
        private val logger = InlineLogger()
    }
}

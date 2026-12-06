package net.rsprox.proxy.binary

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.github.michaelbull.logging.InlineLogger
import io.netty.buffer.ByteBuf
import io.netty.buffer.ByteBufAllocator
import io.netty.buffer.Unpooled
import io.netty.channel.Channel
import net.rsprot.buffer.extensions.toJagByteBuf
import net.rsprot.crypto.xtea.XteaKey
import net.rsprox.cache.Js5MasterIndex
import net.rsprox.cache.OldSchoolCache
import net.rsprox.cache.OldSchoolJs5Framing
import net.rsprox.cache.api.CacheProvider
import net.rsprox.cache.live.LiveConnectionInfo
import net.rsprox.cache.resolver.LiveCacheResolver
import net.rsprox.observer.ObservationException
import net.rsprox.observer.ObservationFailureKind
import net.rsprox.observer.ObservationStage
import net.rsprox.protocol.session.AttributeMap
import net.rsprox.protocol.session.Session
import net.rsprox.proxy.config.BINARY_PATH
import net.rsprox.proxy.plugin.DecoderLoader
import net.rsprox.proxy.plugin.DecodingSession
import net.rsprox.proxy.transcriber.LiveTranscriberSession
import net.rsprox.proxy.unix.UnixSocketConnection
import net.rsprox.proxy.util.NopSessionMonitor
import net.rsprox.shared.SessionMonitor
import net.rsprox.shared.StreamDirection
import net.rsprox.shared.filters.PropertyFilterSetStore
import net.rsprox.shared.indexing.NopBinaryIndex
import net.rsprox.shared.settings.SettingSetStore
import net.rsprox.transcriber.state.SessionState
import net.rsprox.transcriber.state.SessionTracker
import net.rsprox.transcriber.text.TextMessageConsumerContainer
import net.rsprox.transcriber.text.TextTranscriberProvider
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.io.path.Path
import kotlin.io.path.createDirectories
import kotlin.time.TimeSource

public data class BinaryBlob(
    public val header: BinaryHeader,
    public val stream: BinaryStream,
    public val writeIntervalSeconds: Int,
    private val monitor: SessionMonitor<BinaryHeader>,
    private val filters: PropertyFilterSetStore,
    private val settings: SettingSetStore,
    private val liveOldschoolConnection: Boolean,
) {
    private var lastWrite = TimeSource.Monotonic.markNow()
    private var lastWriteSize = 0
    private var closed = false
    private var liveSession: LiveTranscriberSession? = null
    private var recordingReservation: RecordingFileReservation? = null
    private var onRecordingFailure: ((Throwable) -> Unit)? = null
    private val recordingFailureReported = AtomicBoolean()

    @Volatile
    internal var recordingPath: Path? = null
        private set
    private var lastBandwidthUpdate = TimeSource.Monotonic.markNow()
    private var lastOutgoingBytes: Int = 0
    private var lastIncomingBytes: Int = 0
    private var serverChannel: Channel? = null

    public fun liveCache(): CacheProvider {
        return liveSession?.cacheProvider ?: error("Cache unavailable.")
    }

    @Synchronized
    public fun setServerChannel(channel: Channel) {
        this.serverChannel = channel
    }

    @Synchronized
    public fun append(
        direction: StreamDirection,
        packet: ByteBuf,
        serverChannel: Channel,
    ) {
        if (this.serverChannel !== serverChannel) {
            packet.release()
            return
        }
        append(direction, packet)
    }

    /** Appends an already decoded packet from a transport without a relayed server channel. */
    @Synchronized
    public fun append(
        direction: StreamDirection,
        packet: ByteBuf,
    ) {
        if (closed) {
            packet.release()
            throw IllegalStateException("Binary stream is closed.")
        }
        val bytes = packet.readableBytes()
        if (direction == StreamDirection.SERVER_TO_CLIENT) {
            lastIncomingBytes += bytes
        } else {
            lastOutgoingBytes += bytes
        }
        val elapsedMillis = lastBandwidthUpdate.elapsedNow().inWholeMilliseconds
        if (elapsedMillis >= 1000) {
            val incomingBytesPerSecond = lastIncomingBytes * 1000 / elapsedMillis
            val outgoingBytesPerSecond = lastOutgoingBytes * 1000 / elapsedMillis
            monitor.onIncomingBytesPerSecondUpdate(incomingBytesPerSecond)
            monitor.onOutgoingBytesPerSecondUpdate(outgoingBytesPerSecond)
            this.lastIncomingBytes = 0
            this.lastOutgoingBytes = 0
            this.lastBandwidthUpdate = TimeSource.Monotonic.markNow()
        }
        try {
            liveSession?.pass(direction, packet.copy())
        } catch (error: Throwable) {
            packet.release()
            throw error
        }
        stream.append(
            direction,
            packet,
        )
        val interval = writeIntervalSeconds
        if (interval != 0) {
            val elapsed = lastWrite.elapsedNow().inWholeSeconds
            if (elapsed >= interval) {
                lastWrite = TimeSource.Monotonic.markNow()
                write()
            }
        }
    }

    @Synchronized
    public fun close() {
        if (closed) {
            return
        }
        closed = true
        this.serverChannel = null
        write()
        liveSession?.flush()
        this.lastIncomingBytes = 0
        this.lastOutgoingBytes = 0
        this.monitor.onIncomingBytesPerSecondUpdate(-1)
        this.monitor.onOutgoingBytesPerSecondUpdate(-1)
        this.monitor.onLogout(header)
        if (liveOldschoolConnection) {
            try {
                submitKeys()
            } catch (e: Exception) {
                logger.error(e) {
                    "Exception while submitting keys"
                }
            }
        }
    }

    private fun submitKeys() {
        val keys =
            liveSession
                ?.getKeyStorage()
                ?.get() ?: return
        if (keys.isEmpty()) {
            logger.info { "No keys to submit." }
            return
        }
        logger.info { "Submitting ${keys.size} XTEA keys to OpenRS2." }
        val keysArray = keys.values.distinct().toTypedArray()
        val request =
            Request
                .Builder()
                .post(JACKSON.writeValueAsString(keysArray).toRequestBody(JSON))
                .url(XTEA_KEYS_ENDPOINT)
                .build()
        CLIENT.newCall(request).enqueue(
            object : Callback {
                override fun onFailure(
                    call: Call,
                    e: IOException,
                ) {
                    logger.error(e) {
                        "XTEA key submission failed."
                    }
                }

                override fun onResponse(
                    call: Call,
                    response: Response,
                ) {
                    response.use {
                        if (it.isSuccessful) {
                            logger.info { "XTEA key submission successful." }
                        } else {
                            logger.error {
                                "XTEA key submission failed with status code ${it.code}."
                            }
                        }
                    }
                }
            },
        )
    }

    @Synchronized
    public fun shutdown() {
        try {
            liveSession?.shutdown()
        } finally {
            recordingReservation?.close()
        }
    }

    @Synchronized
    public fun reopen(channel: Channel) {
        close()
        this.serverChannel = channel
        closed = false
        val session = liveSession
        if (session == null) {
            this.monitor.onLogin(header)
        } else {
            // Finish the old segment before the monitor creates the reconnect's UI stream.
            session.flush {
                synchronized(this) {
                    if (this.serverChannel === channel) {
                        this.monitor.onLogin(header)
                    }
                }
            }
        }
    }

    private fun write() {
        val path = recordingPath ?: return
        try {
            path.parent.createDirectories()
            write(path)
        } catch (error: Exception) {
            reportRecordingFailure(error)
            throw error
        }
    }

    private fun reportRecordingFailure(error: Throwable) {
        val report = onRecordingFailure ?: return
        if (recordingFailureReported.compareAndSet(false, true)) {
            report(ObservationException(ObservationFailureKind.RECORDING, ObservationStage.RECORDING_SESSION, error))
        }
    }

    private fun write(path: Path) {
        val file = path.toFile()
        if (file.isDirectory) {
            throw IllegalArgumentException("Path does not point to a file: $path")
        }
        val header = header.encode(ByteBufAllocator.DEFAULT).buffer
        val streamCopy = stream.copy()
        val headerBytes = header.readableBytes()
        val streamBytes = streamCopy.readableBytes()
        val array = ByteArray(headerBytes + streamBytes)
        try {
            header.readBytes(array, 0, headerBytes)
        } finally {
            header.release()
        }
        streamCopy.readBytes(array, headerBytes, streamBytes)
        streamCopy.release()
        val parent = path.parent
        val tempFileName = ".${file.name}"
        val tempPath =
            if (parent == null) {
                val root = path.root
                if (root == null) {
                    Path(tempFileName)
                } else {
                    root.resolve(tempFileName)
                }
            } else {
                parent.resolve(tempFileName)
            }
        checkNotNull(tempPath) {
            "Temporary resolved file is null: $path @ $tempFileName"
        }
        try {
            Files.write(
                tempPath,
                array,
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.SYNC,
            )
        } catch (t: Throwable) {
            logger.error(t) {
                "Unable to write buffer to file $tempPath"
            }
            reportRecordingFailure(t)
            return
        }
        try {
            Files.move(tempPath, path, StandardCopyOption.ATOMIC_MOVE)
            logger.info {
                "Appended ${array.size - lastWriteSize} bytes to $path"
            }
            lastWriteSize = array.size
        } catch (t: Throwable) {
            logger.error(t) {
                "Unable to copy temporary binary file to real file: $tempPath"
            }
            reportRecordingFailure(t)
        }
    }

    public fun hookLiveTranscriber(
        key: XteaKey,
        decoderLoader: DecoderLoader,
        binaryFolder: String?,
        unixSocketConnection: UnixSocketConnection?,
    ) {
        check(this.liveSession == null) {
            "Live session already hooked."
        }
        check(this.stream.isEmpty()) {
            "Stream has already been launched - it is impossible to hook mid-session."
        }
        try {
            prepareRecordingPath(binaryFolder)
            val masterIndex =
                Js5MasterIndex.trimmed(
                    header.revision,
                    header.js5MasterIndex,
                )

            val info =
                LiveConnectionInfo(
                    header.worldHost,
                    PORT,
                    header.revision,
                    key,
                    masterIndex,
                    OldSchoolJs5Framing.forMasterIndex(header.revision, header.js5MasterIndex),
                )
            val cache = OldSchoolCache(LiveCacheResolver(info), masterIndex)
            val provider =
                CacheProvider {
                    cache
                }
            initializeLiveTranscriber(provider, decoderLoader, unixSocketConnection)
        } catch (t: Throwable) {
            logger.error(t) {
                "Unable to hook a live transcriber."
            }
        }
    }

    public fun hookLiveTranscriber(
        cache: CacheProvider,
        decoderLoader: DecoderLoader,
        binaryFolder: String?,
        maximumPendingBytes: Int = Int.MAX_VALUE,
        onFailure: (Throwable) -> Unit = {},
    ) {
        check(liveSession == null && stream.isEmpty()) { "Live session has already started." }
        onRecordingFailure = onFailure
        prepareRecordingPath(binaryFolder)
        initializeLiveTranscriber(cache, decoderLoader, null, maximumPendingBytes, onFailure)
    }

    private fun prepareRecordingPath(binaryFolder: String?) {
        check(recordingReservation == null) { "Recording path is already reserved." }
        try {
            recordingReservation =
                binaryFolder?.let { RecordingFileReservation.create(BINARY_PATH.resolve(it), header.fileName()) }
        } catch (error: Exception) {
            if (onRecordingFailure != null) {
                throw ObservationException(ObservationFailureKind.RECORDING, ObservationStage.RECORDING_SESSION, error)
            }
            throw error
        }
        recordingPath = recordingReservation?.target
    }

    public fun flush(afterFlush: () -> Unit) {
        val session = liveSession
        if (session == null) afterFlush() else session.flush(afterFlush)
    }

    private fun initializeLiveTranscriber(
        provider: CacheProvider,
        decoderLoader: DecoderLoader,
        unixSocketConnection: UnixSocketConnection?,
        maximumPendingBytes: Int = Int.MAX_VALUE,
        onFailure: (Throwable) -> Unit = {},
    ) {
        monitor.onCacheUpdate(provider)
        decoderLoader.load(provider, header.revision)
        val latestPlugin = decoderLoader.getDecoderOrNull(header.revision, provider)
        if (latestPlugin == null) {
            logger.info { "Plugin for ${header.revision} missing, no live transcriber hooked." }
            return
        }
        val transcriberProvider = TextTranscriberProvider()
        val consumers = TextMessageConsumerContainer(emptyList())
        val session = Session(header.localPlayerIndex, AttributeMap())
        val decodingSession = DecodingSession(this, latestPlugin)
        val state = SessionState(header.revision, settings)
        val runner =
            transcriberProvider.provide(
                consumers,
                provider,
                monitor,
                filters,
                settings,
                NopBinaryIndex,
                state,
            )
        val sessionTracker =
            SessionTracker(
                state,
                provider.get(),
                monitor,
            )
        val liveSession =
            LiveTranscriberSession(
                session,
                decodingSession,
                runner,
                sessionTracker,
                provider,
                unixSocketConnection,
                maximumPendingBytes,
                onFailure,
            )
        this.liveSession = liveSession
        liveSession.setRevision(header.revision)
    }

    public companion object {
        private const val PORT: Int = 43_594
        private const val XTEA_KEYS_ENDPOINT: String = "https://archive.openrs2.org/keys"
        private val JSON: MediaType = "application/json; charset=utf-8".toMediaType()
        private val JACKSON = jacksonObjectMapper()
        private val CLIENT = OkHttpClient()
        private val logger = InlineLogger()

        public fun decode(
            path: Path,
            filters: PropertyFilterSetStore,
            settings: SettingSetStore,
        ): BinaryBlob {
            val file = path.toFile()
            if (!file.isFile) {
                throw IllegalArgumentException("Path does not point to a file: $path")
            }
            return decode(file.readBytes(), filters, settings)
        }

        public fun decode(
            buf: ByteArray,
            filters: PropertyFilterSetStore,
            settings: SettingSetStore,
        ): BinaryBlob {
            val buffer = Unpooled.wrappedBuffer(buf)
            val header = BinaryHeader.decode(buffer.toJagByteBuf())
            val stream = BinaryStream(buffer.slice())
            return BinaryBlob(
                header,
                stream,
                0,
                NopSessionMonitor,
                filters,
                settings,
                false,
            )
        }
    }
}

package net.rsprox.proxy.replay

import com.github.michaelbull.logging.InlineLogger
import io.netty.channel.Channel
import net.rsprot.protocol.Prot
import net.rsprot.protocol.message.IncomingMessage
import net.rsprox.cache.store.GroupStore
import net.rsprox.proxy.channel.getServerToClientStreamCipher
import net.rsprox.proxy.plugin.RevisionDecoder
import net.rsprox.proxy.unix.UnixSocketConnection
import net.rsprox.shared.StreamDirection
import java.util.concurrent.CancellationException
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import java.util.concurrent.atomic.AtomicReferenceArray

public class ReplaySession(
    override val timeline: ReplayTimeline,
    public val revisionDecoder: RevisionDecoder,
    public val cacheStore: GroupStore,
    private val scheduler: ReplayScheduler = ExecutorReplayScheduler(),
) : ReplayPlaybackSession {
    private val lifecycleLock = Any()
    private val ownedResources = mutableListOf<() -> Unit>()
    private val launchedProcesses = CopyOnWriteArrayList<ProcessHandle>()
    private val closed = AtomicBoolean(false)
    private val clientChannel: AtomicReference<Channel?> = AtomicReference(null)
    private val unixSocketConnection: AtomicReference<UnixSocketConnection?> = AtomicReference(null)
    private val decodedMessages = AtomicReferenceArray<List<IncomingMessage>>(timeline.frames.size)
    private val observerLock = Any()
    private val pendingObserverFrames = ArrayDeque<ReplayFrame>()
    private var initialTranscriptionFinished = false
    private val transcriptCacheLock = Any()
    private val clientLaunchStarted: AtomicBoolean = AtomicBoolean(false)
    private val clientDisconnected: AtomicBoolean = AtomicBoolean(false)
    private val rebuildInProgress: AtomicBoolean = AtomicBoolean(false)

    @Volatile
    public var collapsePacketsDuringSeek: Boolean = true

    @Volatile
    internal var linkPacketGroupsDuringSeek: Boolean = false

    @Volatile
    internal var pruneWorldEntitiesDuringSeek: Boolean = false

    private val rebuildLock: Any = Any()
    private val keepaliveLock: Any = Any()
    private var pendingReconnectRebuild: PendingReconnectRebuild? = null
    private var pendingReconnectAttach: PendingReconnectAttach? = null
    private var pausedKeepaliveTask: ReplayScheduledTask? = null
    private val initialRebuildNormalFrameIndex: Int? by lazy {
        timeline.frames
            .indexOfFirst {
                it.direction == StreamDirection.SERVER_TO_CLIENT && it.prot.isReplayRebuildNormal()
            }.takeIf { it >= 0 }
    }
    private val sendPingProt by lazy {
        revisionDecoder.gameServerProtProvider
            .allProts()
            .filterIsInstance<Prot>()
            .firstOrNull { it.isReplaySendPing() }
    }
    private val packetGroupStartProt by lazy {
        revisionDecoder.gameServerProtProvider
            .allProts()
            .filterIsInstance<Prot>()
            .firstOrNull { it.isReplayPacketGroupStart() }
    }
    private val fastForwardReducer =
        ReplayFastForwardReducer(revisionDecoder, timeline.header.localPlayerIndex) { index ->
            decodedMessages.get(index)?.firstOrNull()
        }
    private val worldEntityPruner =
        ReplaySeekWorlds(timeline, revisionDecoder) { index -> decodedMessages.get(index)?.firstOrNull() }
    public val controller: ReplayPlaybackController =
        ReplayPlaybackController(
            timeline,
            scheduler,
            sink = sink@{ frame ->
                sendReplayFrame(frame)
            },
            fastForwardSink = { frames ->
                sendFastForwardFrames(frames)
            },
            onFinished = {
                logoutClient()
            },
        ).apply {
            planWorldEntityPruning = { start, end, finalRebuild ->
                if (collapsePacketsDuringSeek && pruneWorldEntitiesDuringSeek) {
                    worldEntityPruner.plan(start, end, finalRebuild)
                } else {
                    null
                }
            }
        }

    public fun tryReserveClientLaunch(): Boolean =
        synchronized(lifecycleLock) {
            if (closed.get()) return false
            val reserved = clientLaunchStarted.compareAndSet(false, true)
            if (reserved) {
                clientDisconnected.set(false)
            }
            reserved
        }

    internal fun checkOpen() {
        check(!closed.get()) { "Replay closed during launch" }
    }

    internal fun checkTranscriptionOpen() {
        if (closed.get()) throw CancellationException("Replay closed during transcription")
    }

    internal fun <T> readTranscriptCache(read: (GroupStore) -> T): T {
        return synchronized(transcriptCacheLock) {
            checkTranscriptionOpen()
            read(cacheStore)
        }
    }

    internal fun ownResource(release: () -> Unit) {
        synchronized(lifecycleLock) {
            if (!closed.get()) {
                ownedResources.add(release)
                return
            }
        }
        release()
        checkOpen()
    }

    internal fun ownLaunchedProcesses(
        processes: List<ProcessHandle>,
        stop: () -> Unit,
    ) {
        ownResource(stop)
        launchedProcesses.addAll(processes)
    }

    public fun clearClientLaunchReservation() {
        clientLaunchStarted.set(false)
        clientDisconnected.set(false)
    }

    internal fun attachUnixSocketConnection(connection: UnixSocketConnection) {
        synchronized(observerLock) {
            if (closed.get()) return
            connection.reset()
            pendingObserverFrames.clear()
            unixSocketConnection.set(connection)
        }
    }

    internal fun cacheDecodedMessages(
        frame: ReplayFrame,
        messages: List<IncomingMessage>,
    ) {
        decodedMessages.set(frame.index, messages)
        if (unixSocketConnection.get() == null) return
        synchronized(observerLock) { flushPendingObserverFrames() }
    }

    internal fun finishTranscription() {
        synchronized(observerLock) {
            initialTranscriptionFinished = true
            flushPendingObserverFrames()
        }
    }

    public fun handleLaunchedClientProcessExit() {
        if (hasActiveClient()) {
            return
        }
        synchronized(rebuildLock) {
            pendingReconnectRebuild = null
            pendingReconnectAttach = null
        }
        rebuildInProgress.set(false)
        clientLaunchStarted.set(false)
        clientDisconnected.set(true)
        cancelPausedKeepalive()
    }

    override fun hasClientLaunchStarted(): Boolean {
        return clientLaunchStarted.get()
    }

    override fun hasClientDisconnected(): Boolean {
        return clientDisconnected.get()
    }

    override fun hasActiveClient(): Boolean {
        return clientChannel.get()?.isActive == true
    }

    override fun hasOpenClient(): Boolean = !closed.get() && (hasActiveClient() || launchedProcesses.any { it.isAlive })

    override fun isRebuildInProgress(): Boolean {
        return rebuildInProgress.get()
    }

    public fun attachClientChannel(channel: Channel) {
        if (!attachOpenChannel(channel)) return
        val rebuild =
            synchronized(rebuildLock) {
                pendingReconnectRebuild.also {
                    pendingReconnectRebuild = null
                }
            }
        if (rebuild != null) {
            try {
                controller.stop()
                controller.fastForwardToTick(rebuild.targetTick, rebuild.resumeAfter)
            } finally {
                rebuildInProgress.set(false)
                refreshPausedKeepalive()
            }
        } else {
            controller.play()
            refreshPausedKeepalive()
        }
    }

    public fun shouldTreatReconnectAsCleanLogin(): Boolean {
        return synchronized(rebuildLock) {
            pendingReconnectRebuild?.response == ReconnectResponse.LOGIN_OK
        }
    }

    public fun prepareCleanLoginFromCurrentReconnect() {
        val snapshot = controller.snapshot()
        synchronized(rebuildLock) {
            pendingReconnectRebuild =
                PendingReconnectRebuild(
                    targetTick = snapshot.currentTick,
                    resumeAfter = snapshot.state == ReplayPlaybackState.PLAYING,
                    response = ReconnectResponse.LOGIN_OK,
                )
        }
        rebuildInProgress.set(true)
        controller.beginSeeking()
        refreshPausedKeepalive()
    }

    public fun prepareReconnectBootstrap(): ByteArray? {
        val snapshot = controller.snapshot()
        val resumeAfter = snapshot.state == ReplayPlaybackState.PLAYING
        val payload =
            controller.prepareReconnectBootstrapFromCurrent { frame ->
                frame.reconnectBootstrap(timeline.header.localPlayerIndex)
            } ?: return null
        synchronized(rebuildLock) {
            pendingReconnectAttach = PendingReconnectAttach(resumeAfter)
        }
        return payload
    }

    public fun attachReconnectClientChannel(channel: Channel) {
        if (!attachOpenChannel(channel)) return
        val attach =
            synchronized(rebuildLock) {
                pendingReconnectAttach.also {
                    pendingReconnectAttach = null
                }
            }
        if (attach?.resumeAfter == true) {
            rebuildInProgress.set(false)
            controller.play()
        } else {
            rebuildInProgress.set(false)
            controller.pause()
        }
        refreshPausedKeepalive()
    }

    private fun attachOpenChannel(channel: Channel): Boolean =
        synchronized(lifecycleLock) {
            if (closed.get()) {
                channel.close()
                return false
            }
            clientChannel.getAndSet(channel)?.takeIf { it != channel && it.isActive }?.close()
            clientDisconnected.set(false)
            registerClientCloseListener(channel)
            true
        }

    override fun play() {
        cancelPausedKeepalive()
        controller.play()
        refreshPausedKeepalive()
    }

    override fun pause() {
        controller.pause()
        refreshPausedKeepalive()
    }

    override fun stop() {
        cancelPausedKeepalive()
        val channel = clientChannel.get()
        if (channel != null && channel.isActive) {
            forceReconnectForRebuild(targetTick = 0, resumeAfter = false)
        } else {
            rebuildInProgress.set(false)
            controller.stop()
            refreshPausedKeepalive()
        }
    }

    override fun seekToTick(tick: Int) {
        val snapshot = controller.snapshot()
        val targetTick = tick.coerceIn(0, snapshot.totalTicks)
        if (targetTick == snapshot.currentTick) {
            return
        }
        val resumeAfter = snapshot.state == ReplayPlaybackState.PLAYING
        val channel = clientChannel.get()
        if (channel == null || !channel.isActive) {
            controller.seekToTick(targetTick)
            refreshPausedKeepalive()
            return
        }
        if (targetTick > snapshot.currentTick) {
            controller.fastForwardToTick(targetTick, resumeAfter)
        } else {
            forceReconnectForRebuild(targetTick, resumeAfter)
        }
        refreshPausedKeepalive()
    }

    override fun stepForwardTick(): Int {
        return controller.stepForwardTick().also {
            refreshPausedKeepalive()
        }
    }

    override fun stepBackTick(): Int {
        val target = maxOf(0, controller.snapshot().currentTick - 1)
        seekToTick(target)
        return controller.snapshot().currentTick
    }

    override fun setSpeed(multiplier: Double) {
        controller.setSpeed(multiplier)
    }

    public fun mapBuildComplete() {
        controller.mapBuildComplete()
        refreshPausedKeepalive()
    }

    override fun snapshot(): ReplayPlaybackSnapshot {
        return controller.snapshot()
    }

    override fun close() {
        val resources =
            synchronized(lifecycleLock) {
                if (!closed.compareAndSet(false, true)) return
                ownedResources.toList().asReversed().also { ownedResources.clear() }
            }
        cancelPausedKeepalive()
        rebuildInProgress.set(false)
        synchronized(observerLock) {
            unixSocketConnection.set(null)
            pendingObserverFrames.clear()
        }
        controller.stop()
        logoutClient()
        for (release in resources) {
            try {
                release()
            } catch (error: Exception) {
                logger.warn(error) { "Unable to release a replay resource" }
            }
        }
        try {
            synchronized(transcriptCacheLock) { (cacheStore as? AutoCloseable)?.close() }
        } finally {
            (scheduler as? AutoCloseable)?.close()
        }
    }

    private fun logoutClient() {
        cancelPausedKeepalive()
        clientChannel.getAndSet(null)?.takeIf { it.isActive }?.close()
    }

    private fun sendReplayFrame(frame: ReplayFrame) {
        val channel =
            clientChannel.get()
                ?: return
        if (!channel.isActive) {
            return
        }
        pushDecodedMessages(frame)
        if (frame.direction != StreamDirection.SERVER_TO_CLIENT) {
            return
        }
        val encoded = ReplayPacketEncoder.encode(channel.alloc(), channel.getServerToClientStreamCipher(), frame)
        channel.writeAndFlush(encoded).addListener { future ->
            if (!future.isSuccess) {
                logger.error(future.cause()) {
                    "Unable to send replay frame ${frame.index} (${frame.prot}) at tick ${frame.tick}"
                }
            }
        }
    }

    private fun sendFastForwardFrames(frames: List<ReplayFrame>) {
        val channel =
            clientChannel.get()
                ?: return
        if (!channel.isActive) {
            return
        }
        frames.forEach(::pushDecodedMessages)
        val cipher = channel.getServerToClientStreamCipher()
        val allocator = channel.alloc()
        val collapsePackets = collapsePacketsDuringSeek
        val groupStart = packetGroupStartProt
        val linkHeaderBytes =
            if (collapsePackets && linkPacketGroupsDuringSeek && groupStart?.size == Short.SIZE_BYTES) {
                (if (groupStart.opcode < 0x80) 1 else 2) + groupStart.size
            } else {
                0
            }
        var groupBytes = 0
        var precedingHeaderBytes = 0
        val groupFrames = mutableListOf<ReplayFrame>()

        fun writeRawFrame(frame: ReplayFrame) {
            val encoded = ReplayPacketEncoder.encode(allocator, cipher, frame)
            channel.writeAndFlush(encoded).addListener { future ->
                if (!future.isSuccess) {
                    logger.error(future.cause()) {
                        "Unable to send replay fast-forward frame ${frame.index} (${frame.prot})"
                    }
                }
            }
        }

        fun flushGroup(followingHeaderBytes: Int = 0) {
            if (groupFrames.isEmpty()) {
                return
            }
            if (groupStart == null) {
                groupFrames.forEach { frame ->
                    val encoded = ReplayPacketEncoder.encode(allocator, cipher, frame)
                    channel.write(encoded).addListener { future ->
                        if (!future.isSuccess) {
                            logger.error(future.cause()) { "Unable to send replay fast-forward packet" }
                        }
                    }
                }
                channel.flush()
            } else {
                // Include the next header in this group. The client deducts a linked header's own
                // bytes from the new group length after reading it, so account for those bytes too.
                val advertisedBytes = groupBytes + precedingHeaderBytes + followingHeaderBytes
                channel.write(
                    ReplayPacketEncoder.encode(allocator, cipher, groupStart, packetGroupStartPayload(advertisedBytes)),
                )
                groupFrames.dropLast(1).forEach { frame ->
                    channel.write(ReplayPacketEncoder.encode(allocator, cipher, frame))
                }
                channel
                    .writeAndFlush(ReplayPacketEncoder.encode(allocator, cipher, groupFrames.last()))
                    .addListener { future ->
                        if (!future.isSuccess) {
                            logger.error(future.cause()) {
                                "Unable to send replay fast-forward packet group of $advertisedBytes bytes"
                            }
                        }
                    }
            }
            groupFrames.clear()
            groupBytes = 0
            precedingHeaderBytes = followingHeaderBytes
        }

        val discardedWorldEntityFrames = controller.discardedWorldEntityFrames
        val clientFrames =
            if (discardedWorldEntityFrames.isEmpty()) {
                frames
            } else {
                frames.filterNot {
                    it.index in
                        discardedWorldEntityFrames
                }
            }
        val outgoingFrames = if (collapsePackets) fastForwardReducer.reduce(clientFrames) else clientFrames
        for (frame in outgoingFrames) {
            if (!channel.isActive) {
                break
            }
            if (frame.direction != StreamDirection.SERVER_TO_CLIENT) {
                continue
            }
            if (frame.prot.isReplayPacketGroupMarker()) {
                continue
            }
            val size = frame.replayWireSize()
            if (frame.index == initialRebuildNormalFrameIndex) {
                flushGroup()
                writeRawFrame(frame)
                continue
            }
            if (size > MAX_REPLAY_PACKET_GROUP_BYTES) {
                flushGroup()
                writeRawFrame(frame)
                continue
            }
            if (groupBytes + size > MAX_REPLAY_PACKET_GROUP_BYTES) {
                flushGroup(followingHeaderBytes = linkHeaderBytes)
            }
            groupFrames += frame
            groupBytes += size
        }
        flushGroup()
    }

    private fun pushDecodedMessages(frame: ReplayFrame) {
        if (unixSocketConnection.get() == null) return
        synchronized(observerLock) {
            val connection = unixSocketConnection.get() ?: return
            val messages = decodedMessages.get(frame.index)
            if (pendingObserverFrames.isEmpty() && (messages != null || initialTranscriptionFinished)) {
                messages?.forEach(connection::push)
                return
            }
            // Preserve playback order if the client gets ahead of the transcript decoder.
            pendingObserverFrames.addLast(frame)
        }
    }

    private fun flushPendingObserverFrames() {
        val connection = unixSocketConnection.get() ?: return
        while (pendingObserverFrames.isNotEmpty()) {
            val messages = decodedMessages.get(pendingObserverFrames.first().index)
            if (messages == null && !initialTranscriptionFinished) return
            pendingObserverFrames.removeFirst()
            messages?.forEach(connection::push)
        }
    }

    private fun packetGroupStartPayload(length: Int): ByteArray {
        require(length in 0..Short.MAX_VALUE) {
            "Packet group length out of range: $length"
        }
        return byteArrayOf((length ushr 8).toByte(), length.toByte())
    }

    private fun forceReconnectForRebuild(
        targetTick: Int,
        resumeAfter: Boolean,
    ) {
        synchronized(rebuildLock) {
            pendingReconnectRebuild =
                PendingReconnectRebuild(
                    targetTick = targetTick,
                    resumeAfter = resumeAfter,
                    response = ReconnectResponse.LOGIN_OK,
                )
        }
        rebuildInProgress.set(true)
        controller.beginSeeking()
        cancelPausedKeepalive()
        clientChannel.getAndSet(null)?.takeIf { it.isActive }?.close()
    }

    private fun registerClientCloseListener(channel: Channel) {
        channel.closeFuture().addListener {
            detachClientChannel(channel)
        }
    }

    private fun detachClientChannel(channel: Channel) {
        if (!clientChannel.compareAndSet(channel, null)) {
            return
        }
        synchronized(rebuildLock) {
            pendingReconnectRebuild = null
            pendingReconnectAttach = null
        }
        rebuildInProgress.set(false)
        clientLaunchStarted.set(false)
        clientDisconnected.set(true)
        controller.pause()
        cancelPausedKeepalive()
    }

    private fun refreshPausedKeepalive() {
        val channel = clientChannel.get()
        val shouldRun =
            channel != null &&
                channel.isActive &&
                controller.snapshot().state == ReplayPlaybackState.PAUSED
        synchronized(keepaliveLock) {
            if (!shouldRun) {
                cancelPausedKeepaliveLocked()
            } else if (pausedKeepaliveTask == null) {
                schedulePausedKeepaliveLocked()
            }
        }
    }

    private fun sendPausedKeepalive() {
        synchronized(keepaliveLock) {
            pausedKeepaliveTask = null
        }
        val channel = clientChannel.get()
        if (channel == null || !channel.isActive || controller.snapshot().state != ReplayPlaybackState.PAUSED) {
            refreshPausedKeepalive()
            return
        }
        val prot = sendPingProt
        if (prot == null) {
            logger.warn { "Unable to send replay pause keepalive: SEND_PING prot is unavailable" }
            return
        }
        val payloadSize = prot.size
        if (payloadSize < 0) {
            logger.warn { "Unable to send replay pause keepalive: SEND_PING has unexpected variable size $payloadSize" }
            return
        }
        val encoded =
            ReplayPacketEncoder.encode(
                channel.alloc(),
                channel.getServerToClientStreamCipher(),
                prot,
                ByteArray(payloadSize),
            )
        channel.writeAndFlush(encoded).addListener { future ->
            if (!future.isSuccess) {
                logger.error(future.cause()) {
                    "Unable to send replay pause keepalive"
                }
            }
        }
        refreshPausedKeepalive()
    }

    private fun cancelPausedKeepalive() {
        synchronized(keepaliveLock) {
            cancelPausedKeepaliveLocked()
        }
    }

    private fun cancelPausedKeepaliveLocked() {
        pausedKeepaliveTask?.cancel()
        pausedKeepaliveTask = null
    }

    private fun schedulePausedKeepaliveLocked() {
        pausedKeepaliveTask =
            scheduler.schedule(PAUSED_KEEPALIVE_INTERVAL_MILLIS) {
                sendPausedKeepalive()
            }
    }

    private enum class ReconnectResponse {
        LOGIN_OK,
    }

    private data class PendingReconnectRebuild(
        val targetTick: Int,
        val resumeAfter: Boolean,
        val response: ReconnectResponse,
    )

    private data class PendingReconnectAttach(
        val resumeAfter: Boolean,
    )

    private companion object {
        private val logger = InlineLogger()
        private const val PAUSED_KEEPALIVE_INTERVAL_MILLIS: Long = 5_000
    }
}

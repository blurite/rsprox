package net.rsprox.observer.linux.internal

import net.rsprox.observer.linux.LinuxPermissionException
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.net.InetSocketAddress
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.locks.LockSupport
import net.rsprox.observer.linux.LinuxObservationProtocol as Protocol

/** The tracing thread never writes to a potentially blocked GUI pipe. EOF requests a detach. */
internal class ObserverPipe(
    private val maximumBytes: Int,
) : AutoCloseable {
    val stopping = AtomicBoolean()
    private val tracer = Thread.currentThread()
    private val output = DataOutputStream(BufferedOutputStream(System.out))
    private val frames = ArrayBlockingQueue<ByteArray>(MAX_QUEUED_FRAMES)
    private val queuedBytes = AtomicLong()
    private val acknowledgement = AtomicLong(NO_CAPTURE)

    @Volatile private var pending: CompletableFuture<Unit>? = null

    @Volatile private var failure: Throwable? = null
    private val writer = Thread(::writeFrames, "Linux observer events").apply { isDaemon = true }

    init {
        writer.start()
        Thread(::readCommands, "Linux observer control").apply { isDaemon = true }.start()
    }

    fun ready() = publish { writeByte(Protocol.READY) }

    fun disconnected(connection: Long) =
        publish {
            writeByte(Protocol.DISCONNECTED)
            writeLong(connection)
        }

    fun bytes(
        connection: Long,
        incoming: Boolean,
        bytes: ByteArray,
    ) = publish {
        writeByte(Protocol.BYTES)
        writeLong(connection)
        writeBoolean(incoming)
        writeInt(bytes.size)
        write(bytes)
    }

    fun capture(
        connection: Long,
        endpoint: InetSocketAddress? = null,
        serverPrefixBytes: Int = 0,
        initializations: List<NativeCipherContext.Initialization> = emptyList(),
    ) {
        check(pending == null)
        val response = CompletableFuture<Unit>()
        pending = response
        acknowledgement.set(connection)
        try {
            publish {
                writeByte(
                    when {
                        endpoint == null -> Protocol.CAPTURE
                        initializations.isEmpty() -> Protocol.JVM_CAPTURE
                        else -> Protocol.NATIVE_CAPTURE
                    },
                )
                writeLong(connection)
                if (endpoint != null) {
                    val address = endpoint.address.address
                    writeByte(address.size)
                    write(address)
                    writeInt(endpoint.port)
                }
                if (initializations.isNotEmpty()) {
                    require(endpoint != null && initializations.size == 2)
                    writeInt(serverPrefixBytes)
                    for (value in initializations) {
                        value.seed.forEach(::writeInt)
                        write(value.state)
                    }
                }
            }
            response.get(CAPTURE_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)
            checkActive()
        } finally {
            acknowledgement.set(NO_CAPTURE)
            pending = null
        }
    }

    fun failed(error: Throwable) {
        // Make room for a terminal explanation even when traffic exhausted the queue.
        while (true) queuedBytes.addAndGet(-(frames.poll() ?: break).size.toLong())
        val permission =
            error is LinuxPermissionException ||
                (error is LinuxApi.Failure && error.code in setOf(LinuxApi.EPERM, LinuxApi.EACCES))
        val event =
            when {
                error is LinuxCaptureLossException -> Protocol.CAPTURE_LOSS
                permission -> Protocol.PERMISSION_FAILED
                else -> Protocol.FAILED
            }
        val frame =
            ByteArrayOutputStream()
                .also {
                    DataOutputStream(it).use { output ->
                        output.writeByte(event)
                        output.writeUTF((error.message ?: "Linux observation failed.").take(MAX_ERROR_CHARACTERS))
                    }
                }.toByteArray()
        queuedBytes.addAndGet(frame.size.toLong())
        if (!frames.offer(frame)) {
            queuedBytes.addAndGet(-frame.size.toLong())
            throw IOException("Linux terminal diagnostic could not be queued.")
        }
    }

    fun checkActive() {
        failure?.let { throw IOException("Linux observation pipe failed.", it) }
        if (stopping.get()) throw IOException("Linux observation was stopped.")
    }

    private fun publish(body: DataOutputStream.() -> Unit) {
        failure?.let { throw IOException("Linux observation pipe failed.", it) }
        val bytes = ByteArrayOutputStream().also { DataOutputStream(it).use(body) }.toByteArray()
        if (queuedBytes.addAndGet(bytes.size.toLong()) > maximumBytes || !frames.offer(bytes)) {
            queuedBytes.addAndGet(-bytes.size.toLong())
            throw LinuxCaptureLossException("Observation cannot keep up with client traffic.")
        }
    }

    private fun writeFrames() {
        try {
            while (true) {
                val frame = frames.take()
                if (frame.isEmpty()) return
                output.writeInt(frame.size)
                output.write(frame)
                output.flush()
                queuedBytes.addAndGet(-frame.size.toLong())
            }
        } catch (error: Throwable) {
            stop(error)
        }
    }

    private fun readCommands() {
        try {
            val input = DataInputStream(BufferedInputStream(System.`in`))
            while (true) {
                when (input.read()) {
                    -1, Protocol.STOP -> {
                        stop(null)
                        return
                    }
                    Protocol.CAPTURED -> {
                        val connection = input.readLong()
                        check(connection == acknowledgement.get() && connection != NO_CAPTURE)
                        pending?.complete(Unit) ?: throw IOException("Unexpected capture acknowledgement.")
                    }
                    else -> throw IOException("Invalid Linux observer command.")
                }
            }
        } catch (error: Throwable) {
            stop(error)
        }
    }

    private fun stop(error: Throwable?) {
        if (error != null) failure = error
        stopping.set(true)
        pending?.completeExceptionally(IOException("Observation consumer stopped.", error))
        LockSupport.unpark(tracer)
    }

    override fun close() {
        if (failure == null) {
            runCatching { publish { writeByte(Protocol.STOPPED) } }
            frames.offer(ByteArray(0))
            writer.join(WRITER_JOIN_MILLIS)
        }
    }

    private companion object {
        const val MAX_QUEUED_FRAMES = 4096
        const val CAPTURE_TIMEOUT_MILLIS = 800L
        const val WRITER_JOIN_MILLIS = 1000L
        const val MAX_ERROR_CHARACTERS = 2048
        const val NO_CAPTURE = -1L
    }
}

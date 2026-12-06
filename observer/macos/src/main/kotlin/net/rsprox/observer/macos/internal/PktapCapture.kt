package net.rsprox.observer.macos.internal

import com.sun.jna.Library
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.ptr.PointerByReference
import net.rsprox.observer.macos.MacBroker
import net.rsprox.observer.macos.MacCaptureLossException
import net.rsprox.observer.macos.MacProtocol
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.CountDownLatch
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/** One system PKTAP stream shared by all observed clients; only their TCP packets leave the broker. */
internal object PktapCapture {
    @Suppress("ktlint:standard:function-naming")
    private interface Api : Library {
        fun pcap_create(
            device: String,
            error: Pointer,
        ): Pointer?

        fun pcap_set_snaplen(
            handle: Pointer,
            length: Int,
        ): Int

        fun pcap_set_timeout(
            handle: Pointer,
            milliseconds: Int,
        ): Int

        fun pcap_set_buffer_size(
            handle: Pointer,
            bytes: Int,
        ): Int

        fun pcap_set_want_pktap(
            handle: Pointer,
            enabled: Int,
        ): Int

        fun pcap_activate(handle: Pointer): Int

        fun pcap_datalink(handle: Pointer): Int

        fun pcap_setnonblock(
            handle: Pointer,
            enabled: Int,
            error: Pointer,
        ): Int

        fun pcap_next_ex(
            handle: Pointer,
            header: PointerByReference,
            bytes: PointerByReference,
        ): Int

        fun pcap_stats(
            handle: Pointer,
            stats: Pointer,
        ): Int

        fun pcap_geterr(handle: Pointer): String

        fun pcap_close(handle: Pointer)

        fun pcap_lib_version(): String
    }

    private val api: Api by lazy { Native.load("pcap", Api::class.java) }
    private val lock = Object()
    private val subscriptions = HashSet<Subscription>()
    private var active = false
    private var started = false
    private val queuedBytes = AtomicInteger()

    fun checkAvailable() {
        require(api.pcap_lib_version().isNotBlank())
    }

    internal class Subscription(
        val pid: Int,
        private val maximum: Int,
    ) : AutoCloseable {
        private val ready = CountDownLatch(1)
        private val queue = LinkedBlockingQueue<MacBroker.Packet>(MAX_QUEUED_PACKETS)
        private val bytes = AtomicInteger()
        private var closed = false

        @Volatile private var failure: IOException? = null

        fun ready() = ready.countDown()

        @Synchronized fun fail(error: IOException) {
            closed = true
            failure = error
            clear()
            ready.countDown()
        }

        fun awaitReady() {
            if (!ready.await(10, TimeUnit.SECONDS)) throw IOException("macOS traffic capture did not start.")
            failure?.let { throw it }
        }

        @Synchronized fun publish(packet: MacBroker.Packet) {
            if (closed) return
            val cost = packet.payload.size + PACKET_OVERHEAD
            bytes.addAndGet(cost)
            val global = queuedBytes.addAndGet(cost)
            if (bytes.get() > maximum || global > MacProtocol.MAX_BUFFER || !queue.offer(packet)) {
                bytes.addAndGet(-cost)
                queuedBytes.addAndGet(-cost)
                fail(MacCaptureLossException("macOS traffic capture cannot keep up with the client."))
            }
        }

        fun next(): MacBroker.Packet? {
            failure?.let { throw it }
            val packet = queue.poll(1, TimeUnit.SECONDS) ?: return null
            bytes.addAndGet(-packet.payload.size - PACKET_OVERHEAD)
            queuedBytes.addAndGet(-packet.payload.size - PACKET_OVERHEAD)
            failure?.let { throw it }
            return packet
        }

        override fun close() {
            synchronized(this) {
                closed = true
                clear()
            }
            synchronized(lock) { subscriptions.remove(this) }
        }

        private fun clear() {
            while (true) {
                val packet = queue.poll() ?: break
                val cost = packet.payload.size + PACKET_OVERHEAD
                bytes.addAndGet(-cost)
                queuedBytes.addAndGet(-cost)
            }
        }
    }

    fun subscribe(
        pid: Int,
        maximum: Int,
    ): Subscription {
        val subscription = Subscription(pid, maximum)
        synchronized(lock) {
            subscriptions.add(subscription)
            if (active) subscription.ready()
            if (!started) {
                started = true
                Thread(::run, "macOS packet capture").apply { isDaemon = true }.start()
            }
            lock.notifyAll()
        }
        try {
            subscription.awaitReady()
            return subscription
        } catch (error: Exception) {
            subscription.close()
            throw error
        }
    }

    private fun run() {
        while (true) {
            synchronized(lock) { while (subscriptions.isEmpty()) lock.wait() }
            try {
                capture()
            } catch (error: Exception) {
                synchronized(lock) {
                    active = false
                    subscriptions.forEach {
                        it.fail(
                            if (error is IOException) {
                                error
                            } else {
                                IOException(
                                    "macOS packet capture failed.",
                                    error,
                                )
                            },
                        )
                    }
                    subscriptions.clear()
                }
            }
        }
    }

    private fun capture() =
        Memory(PCAP_ERROR_BYTES).use { error ->
            error.clear()
            val handle = api.pcap_create("pktap,all", error) ?: throw IOException(error.getString(0))

            fun checked(value: Int) {
                if (value != 0) throw IOException(api.pcap_geterr(handle))
            }
            try {
                checked(api.pcap_set_snaplen(handle, MacProtocol.MAX_PACKET))
                checked(api.pcap_set_timeout(handle, 50))
                checked(api.pcap_set_buffer_size(handle, CAPTURE_BUFFER_BYTES))
                checked(api.pcap_set_want_pktap(handle, 1))
                if (api.pcap_activate(handle) < 0) throw IOException(api.pcap_geterr(handle))
                if (api.pcap_datalink(handle) != DARWIN_DLT_PKTAP) throw IOException("macOS PKTAP is unavailable.")
                checked(api.pcap_setnonblock(handle, 1, error))
                synchronized(lock) {
                    active = true
                    subscriptions.forEach(Subscription::ready)
                }
                val header = PointerByReference()
                val data = PointerByReference()
                var lastStats = System.nanoTime()
                while (true) {
                    val targets = synchronized(lock) { subscriptions.toList() }
                    if (targets.isEmpty()) {
                        synchronized(lock) { if (subscriptions.isEmpty()) active = false }
                        if (!active) break
                    }
                    when (val result = api.pcap_next_ex(handle, header, data)) {
                        0 -> Thread.sleep(5)
                        1 -> {
                            val captured = header.value.getInt(TIMEVAL_BYTES)
                            val original = header.value.getInt(TIMEVAL_BYTES + 4)
                            require(captured in MIN_PKTAP_BYTES..MacProtocol.MAX_PACKET) { "Invalid PKTAP packet." }
                            val pointer = data.value
                            val v2 = pointer.getInt(PKTAP_FLAGS_OFFSET) and PKTAP_V2_FLAG != 0
                            if (!v2 &&
                                pointer.getInt(4) != 1
                            ) {
                                throw MacCaptureLossException("macOS reported a lost capture packet.")
                            }
                            require(captured >= if (v2) 40 else 88) { "Truncated PKTAP process metadata." }
                            val pid = pointer.getInt(if (v2) 28 else 52)
                            val effective = pointer.getInt(if (v2) 32 else 84)
                            val selected =
                                synchronized(lock) { subscriptions.filter { it.pid == pid || it.pid == effective } }
                            if (selected.isNotEmpty()) {
                                if (captured !=
                                    original
                                ) {
                                    throw MacCaptureLossException("Truncated client traffic; capture stopped.")
                                }
                                val packet = PktapPacket.parse(pointer.getByteArray(0, captured), v2) ?: continue
                                selected.forEach { it.publish(packet) }
                            }
                        }
                        else -> throw IOException("macOS capture returned $result: ${api.pcap_geterr(handle)}")
                    }
                    if (System.nanoTime() - lastStats >= TimeUnit.SECONDS.toNanos(1)) {
                        checkDrops(handle)
                        lastStats = System.nanoTime()
                    }
                }
                checkDrops(handle)
            } finally {
                api.pcap_close(handle)
            }
        }

    private fun checkDrops(handle: Pointer) =
        Memory(64).use { stats ->
            stats.clear()
            if (api.pcap_stats(handle, stats) != 0) throw IOException(api.pcap_geterr(handle))
            if (stats.getInt(4) != 0 ||
                stats.getInt(8) != 0
            ) {
                throw MacCaptureLossException("macOS dropped network data; capture stopped.")
            }
        }

    private const val MAX_QUEUED_PACKETS = 16_384
    private const val PACKET_OVERHEAD = 128
    private const val PCAP_ERROR_BYTES = 256L
    private const val CAPTURE_BUFFER_BYTES = 8 * 1024 * 1024
    private const val DARWIN_DLT_PKTAP = 149
    private const val TIMEVAL_BYTES = 16L
    private const val PKTAP_FLAGS_OFFSET = 36L
    private const val PKTAP_V2_FLAG = 0x00080000
    private const val MIN_PKTAP_BYTES = 40
}

/** PKTAP pre-length skips Ethernet/loopback headers; IP lengths exclude link-layer padding. */
internal object PktapPacket {
    fun parse(
        bytes: ByteArray,
        v2: Boolean,
    ): MacBroker.Packet? {
        val local = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val length = if (v2) bytes[0].toInt() and 255 else local.getInt(0)
        require(length in 40..bytes.size) { "Invalid PKTAP header." }
        if (!v2 && local.getInt(4) != 1) throw MacCaptureLossException("macOS reported a lost capture packet.")
        val family = local.getInt(if (v2) 16 else 40)
        if (family != AF_INET && family != AF_INET6) return null
        val preamble = if (v2) local.getShort(8).toInt() and 65535 else local.getInt(44)
        val ip = length + preamble
        require(preamble >= 0 && ip >= length && ip <= bytes.size - 20)
        val network = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN)
        val version = bytes[ip].toInt() ushr 4 and 15
        val source: ByteArray
        val destination: ByteArray
        val end: Int
        var tcp: Int
        if (family == AF_INET && version == 4) {
            if (bytes[ip + 9].toInt() and 255 != IPPROTO_TCP) return null
            tcp = ip + (bytes[ip].toInt() and 15) * 4
            end = ip + (network.getShort(ip + 2).toInt() and 65535)
            require(tcp >= ip + 20 && end >= tcp + 20 && end <= bytes.size)
            if (network.getShort(ip + 6).toInt() and 0x3fff !=
                0
            ) {
                throw IOException("Fragmented client traffic is unsupported.")
            }
            source = bytes.copyOfRange(ip + 12, ip + 16)
            destination = bytes.copyOfRange(ip + 16, ip + 20)
        } else if (family == AF_INET6 && version == 6) {
            require(ip <= bytes.size - 40)
            end = ip + 40 + (network.getShort(ip + 4).toInt() and 65535)
            require(end <= bytes.size)
            source = bytes.copyOfRange(ip + 8, ip + 24)
            destination = bytes.copyOfRange(ip + 24, ip + 40)
            var next = bytes[ip + 6].toInt() and 255
            tcp = ip + 40
            var extensions = 0
            while (next != IPPROTO_TCP) {
                if (next == IPV6_FRAGMENT) throw IOException("Fragmented client traffic is unsupported.")
                if (next !in setOf(IPV6_HOP, IPV6_ROUTING, IPV6_DESTINATION, IPPROTO_AH)) return null
                require(++extensions <= 8 && tcp <= end - 8)
                val size =
                    if (next ==
                        IPPROTO_AH
                    ) {
                        ((bytes[tcp + 1].toInt() and 255) + 2) * 4
                    } else {
                        ((bytes[tcp + 1].toInt() and 255) + 1) *
                            8
                    }
                next = bytes[tcp].toInt() and 255
                tcp += size
            }
            require(tcp <= end - 20)
        } else {
            throw IOException("Invalid client IP packet.")
        }
        val header = (bytes[tcp + 12].toInt() ushr 4 and 15) * 4
        require(header >= 20 && tcp + header <= end)
        return MacBroker.Packet(
            InetSocketAddress(InetAddress.getByAddress(source), network.getShort(tcp).toInt() and 65535),
            InetSocketAddress(InetAddress.getByAddress(destination), network.getShort(tcp + 2).toInt() and 65535),
            Integer.toUnsignedLong(network.getInt(tcp + 4)),
            bytes[tcp + 13].toInt() and 255,
            bytes.copyOfRange(tcp + header, end),
        )
    }

    private const val AF_INET = 2
    private const val AF_INET6 = 30
    private const val IPPROTO_TCP = 6
    private const val IPV6_HOP = 0
    private const val IPV6_ROUTING = 43
    private const val IPV6_FRAGMENT = 44
    private const val IPV6_DESTINATION = 60
    private const val IPPROTO_AH = 51
}

package net.rsprox.observer.internal.windows

import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.NativeLibrary
import com.sun.jna.Pointer
import com.sun.jna.WString
import com.sun.jna.platform.win32.Win32Exception
import com.sun.jna.ptr.IntByReference
import com.sun.jna.ptr.LongByReference
import net.rsprox.observer.LoginCapture
import net.rsprox.observer.ObservationEvent
import net.rsprox.observer.ObservationException
import net.rsprox.observer.ObservationFailureKind
import net.rsprox.observer.ObservationStage
import net.rsprox.observer.ObservationStatus
import net.rsprox.observer.ProcessIdentity
import net.rsprox.observer.TrafficDirection
import net.rsprox.observer.internal.EventMailbox
import net.rsprox.observer.internal.NetworkObserver
import net.rsprox.observer.internal.ServerLoginProbe
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.logging.Level
import java.util.logging.Logger

/** Thread-owned Win64 debug loop. Hardware execution breakpoints leave client code intact. */
internal class WindowsNetworkObserver(
    private val identity: ProcessIdentity,
    private val reader: LoginCapture,
    private val mailbox: EventMailbox,
) : NetworkObserver {
    private val stopping = AtomicBoolean()
    private val kernel = WindowsApi.kernel
    private var process: Pointer? = null
    private val threads = HashMap<Int, ThreadState>()
    private val connections = HashMap<Long, Connection>()
    private var sequence = 0L
    private var addresses: LongArray? = null
    private var armed = false
    private var ready = false
    private var initializationAddress = 0L
    private val awaitingInitialization = HashSet<Long>()

    private class ThreadState(
        val handle: Pointer,
    ) : AutoCloseable {
        // CONTEXT must be aligned to 16 bytes, including on JNA allocators with 8-byte alignment.
        private val storage = Memory(1248 + 15L)
        val context: Pointer = storage.share((16 - (Pointer.nativeValue(storage) and 15)) and 15)
        var original: LongArray? = null
        var pending: Call? = null
        var initialization: Initialization? = null

        fun load() {
            context.setInt(48, 0x100013)
            WindowsApi.check(WindowsApi.kernel.GetThreadContext(handle, context), "GetThreadContext")
        }

        fun apply() = WindowsApi.check(WindowsApi.kernel.SetThreadContext(handle, context), "SetThreadContext")

        override fun close() {
            storage.close()
        }
    }

    private class Connection(
        val socket: Long,
        val id: Long,
        val endpoint: InetSocketAddress? = null,
    ) {
        var game: Boolean? = null
        val sent = ByteArrayOutputStream(16)
        val login = ServerLoginProbe()
        var captured = false
        var loginAssociated = false
        var serverPrefixBytes = 0
        var calls = 0
        var closed = false
        var ended = false
    }

    private data class Buffer(
        val address: Long,
        val length: Int,
    )

    private class Call(
        val operation: Int,
        val connection: Connection?,
        val buffers: List<Buffer>,
        val length: Int,
        val flags: Int,
        val outgoing: ByteArray?,
        val stack: Long,
        val transferred: Long,
    )

    override fun run() {
        val pid = identity.pid.toInt()
        val handle =
            kernel.OpenProcess(PROCESS_CAPTURE_ACCESS, false, pid)
                ?: throw Win32Exception(Native.getLastError())
        process = handle
        var attached = false
        var eventPending = false
        var eventTid = 0
        var eventStatus = CONTINUE
        var exited = false
        var breakRequested = false
        var debugProcessHandle: Pointer? = null
        val names =
            if (reader.networkApi ==
                "wsa"
            ) {
                listOf("WSASend", "WSARecv", "closesocket", "connect")
            } else {
                listOf("send", "recv", "closesocket", "connect")
            }
        val winsock = NativeLibrary.getInstance("ws2_32")
        val localBase = Pointer.nativeValue(kernel.GetModuleHandleW(WString("ws2_32.dll")))
        require(localBase != 0L)
        val rvas = names.map { Pointer.nativeValue(winsock.getFunction(it)) - localBase }
        Memory(256).use { event ->
            try {
                check(WindowsApi.identity(handle, identity.pid) == identity) { "Client process identity changed." }
                if (!awaitStartup()) return
                check(WindowsApi.identity(handle, identity.pid) == identity) { "Client process identity changed." }
                if (stopping.get()) return
                WindowsApi.check(kernel.DebugActiveProcess(pid), "DebugActiveProcess")
                attached = true
                WindowsApi.check(kernel.DebugSetProcessKillOnExit(false), "DebugSetProcessKillOnExit")
                while (!exited) {
                    if (stopping.get() && !breakRequested) {
                        WindowsApi.check(kernel.DebugBreakProcess(handle), "DebugBreakProcess")
                        breakRequested = true
                    }
                    if (!kernel.WaitForDebugEvent(event, 20)) {
                        if (Native.getLastError() == 121) continue
                        WindowsApi.check(false, "WaitForDebugEvent")
                    }
                    eventPending = true
                    eventTid = event.getInt(8)
                    require(event.getInt(4) == pid) { "Unexpected debug event process." }
                    eventStatus = CONTINUE
                    val kind = event.getInt(0)
                    if (kind == 2 || kind == 3) {
                        if (kind == 3) {
                            debugProcessHandle = event.getPointer(24)
                            initializationAddress = reader.initializationRva?.let { event.getLong(40) + it } ?: 0L
                            if (initializationAddress != 0L) {
                                val expected = reader.initializationPrefix
                                require(expected.isNotEmpty() && expected.size <= MAX_INITIALIZATION_PREFIX_BYTES)
                                require(read(initializationAddress, expected.size).contentEquals(expected)) {
                                    "The running executable differs from the analyzed native client."
                                }
                            }
                        }
                        val thread =
                            event.getPointer(if (kind == 3) 32 else 16)
                                ?: throw IOException("Observed thread handle is unavailable.")
                        val state = ThreadState(thread)
                        check(threads.putIfAbsent(eventTid, state) == null) { "Duplicate debug thread identity." }
                        if (armed && addresses != null) {
                            arm(state)
                            // Early startup can restore a thread's initial CONTEXT after attach,
                            // clearing its debug registers. Refresh idle threads as workers appear.
                            refreshIdleThreads(state)
                        }
                    }
                    if (kind == 3 || kind == 6) {
                        val file = event.getPointer(16)
                        if (file != null) {
                            try {
                                if (kind == 6) {
                                    val path = CharArray(32768)
                                    val length = kernel.GetFinalPathNameByHandleW(file, path, path.size, 0)
                                    if (length in 1 until path.size &&
                                        String(path, 0, length).endsWith("\\ws2_32.dll", true)
                                    ) {
                                        val base = event.getLong(24)
                                        addresses = rvas.map { base + it }.toLongArray()
                                        if (armed) {
                                            threads.values.forEach(::arm)
                                            markReady()
                                        }
                                    }
                                }
                            } finally {
                                kernel.CloseHandle(file)
                            }
                        }
                    }
                    var detach = false
                    if (kind == 1) {
                        val code = event.getInt(16)
                        eventStatus = UNHANDLED
                        if (code == BREAK && breakRequested) {
                            eventStatus = CONTINUE
                            restore()
                            detach = true
                        } else if (code == BREAK && !armed) {
                            eventStatus = CONTINUE
                            armed = true
                            if (addresses != null) {
                                threads.values.forEach(::arm)
                                markReady()
                            }
                        } else if (code == STEP && armed) {
                            val state = threads.getValue(eventTid)
                            state.load()
                            val hits = state.context.getLong(104).toInt() and 15
                            if (hits != 0) {
                                eventStatus = CONTINUE
                                if (hits and 4 != 0) {
                                    when {
                                        state.initialization != null -> initialized(state)
                                        state.pending != null -> returned(state)
                                        event.getLong(
                                            EXCEPTION_ADDRESS_OFFSET,
                                        ) == initializationAddress -> initializing(state)
                                        else -> connecting(state)
                                    }
                                } else if (hits and 11 != 0) {
                                    entered(state, hits)
                                }
                                state.context.setLong(104, 0)
                                state.context.setInt(68, state.context.getInt(68) or 0x10000)
                                state.apply()
                            }
                        }
                    }
                    if (kind == 4) {
                        val state = threads.remove(eventTid)
                        try {
                            if (state?.pending?.connection?.game ==
                                true
                            ) {
                                throw ObservationException(
                                    ObservationFailureKind.CAPTURE_LOSS,
                                    ObservationStage.CAPTURING_TRAFFIC,
                                )
                            }
                        } finally {
                            state?.close()
                        }
                    }
                    if (kind == 5) exited = true
                    WindowsApi.check(kernel.ContinueDebugEvent(pid, eventTid, eventStatus), "ContinueDebugEvent")
                    eventPending = false
                    if (detach) {
                        WindowsApi.check(kernel.DebugActiveProcessStop(pid), "DebugActiveProcessStop")
                        attached = false
                        break
                    }
                }
            } finally {
                // Every exception path resumes the outstanding event before detaching.
                var cleanupFailure: Exception? = null
                try {
                    if (eventPending) {
                        try {
                            restore()
                        } catch (error: Exception) {
                            cleanupFailure = error
                        } finally {
                            kernel.ContinueDebugEvent(pid, eventTid, eventStatus)
                        }
                    }
                } finally {
                    val detached = !attached || exited || kernel.DebugActiveProcessStop(pid)
                    // ContinueDebugEvent closes exited-thread/process handles. Detach does not:
                    // the remaining handles supplied by CREATE_* events still belong to us.
                    if (detached && !exited) {
                        threads.values.forEach { kernel.CloseHandle(it.handle) }
                        debugProcessHandle?.let { kernel.CloseHandle(it) }
                    }
                    threads.values.forEach { it.close() }
                    threads.clear()
                    kernel.CloseHandle(handle)
                    process = null
                }
                if (cleanupFailure != null) {
                    Logger.getLogger(javaClass.name).log(
                        Level.SEVERE,
                        "Cannot restore all observed thread contexts.",
                        cleanupFailure,
                    )
                }
            }
        }
        connections.values.filter { it.game == true && !it.ended }.forEach {
            publish(ObservationEvent.Disconnected(it.id))
        }
        connections.clear()
    }

    /** Polling reads only; this must complete before DebugActiveProcess can suspend any client thread. */
    private fun awaitStartup(): Boolean {
        val startup = reader.windowsStartup ?: return true
        mailbox.publish(
            EventMailbox.Item.Status(
                ObservationStatus.PREPARING,
                "Waiting for the client's input setup before capture.",
            ),
        )
        val started = System.nanoTime()
        val module = LongArray(1)
        val needed = IntByReference()
        val handle = checkNotNull(process)
        while (!stopping.get()) {
            when (kernel.WaitForSingleObject(handle, 0)) {
                PROCESS_EXITED -> return false
                PROCESS_RUNNING -> Unit
                else -> throw Win32Exception(Native.getLastError())
            }
            if (kernel.K32EnumProcessModulesEx(handle, module, Long.SIZE_BYTES, needed, MODULES_64_BIT)) {
                if (needed.value >= Long.SIZE_BYTES && module[0] != 0L) {
                    val ready =
                        try {
                            startup.ready { rva, length -> read(module[0] + rva, length) }
                        } catch (error: IllegalArgumentException) {
                            throw ObservationException(
                                ObservationFailureKind.CLIENT_LAYOUT,
                                ObservationStage.ANALYZING_CLIENT,
                                error,
                            )
                        }
                    if (ready) {
                        Logger.getLogger(javaClass.name).info(
                            "Native input setup confirmed before debugger attachment for PID ${identity.pid}.",
                        )
                        return true
                    }
                }
            } else if (Native.getLastError() != PARTIAL_COPY) {
                throw Win32Exception(Native.getLastError())
            }
            if (System.nanoTime() - started >= TimeUnit.MINUTES.toNanos(STARTUP_TIMEOUT_MINUTES)) {
                throw ObservationException(
                    ObservationFailureKind.PREPARATION,
                    ObservationStage.PREPARING_CLIENT,
                    IOException("The client's input setup was not confirmed; no debugger was attached."),
                )
            }
            Thread.sleep(STARTUP_POLL_MILLIS)
        }
        return false
    }

    private data class Initialization(
        val address: Long,
        val seed: IntArray,
        val stack: Long,
    )

    private fun idleAddress(): Long =
        if (initializationAddress == 0L && !reader.requiresConnectionAddress) {
            0L
        } else if (awaitingInitialization.isNotEmpty()) {
            initializationAddress
        } else {
            addresses?.get(CONNECT_INDEX) ?: 0L
        }

    private fun idleControl(): Long =
        if (initializationAddress == 0L && !reader.requiresConnectionAddress) 0x45 else 0x55

    private fun refreshIdleThreads(exclude: ThreadState) {
        for (state in threads.values) {
            if (state !== exclude && state.pending == null && state.initialization == null) arm(state)
        }
    }

    private fun connecting(state: ThreadState) {
        check(initializationAddress != 0L || reader.requiresConnectionAddress)
        val context = state.context
        val length = context.getInt(184)
        if (length !in IPV4_ADDRESS_BYTES..MAX_SOCKET_ADDRESS_BYTES) return
        val address = read(context.getLong(136), length)
        val family =
            ByteBuffer
                .wrap(address)
                .order(ByteOrder.LITTLE_ENDIAN)
                .short
                .toInt() and 65535
        val port = ((address[2].toInt() and 255) shl 8) or (address[3].toInt() and 255)
        val bytes =
            when {
                family == AF_INET -> address.copyOfRange(IPV4_ADDRESS_OFFSET, IPV4_ADDRESS_OFFSET + 4)
                family == AF_INET6 && length >= IPV6_ADDRESS_BYTES ->
                    address.copyOfRange(
                        IPV6_ADDRESS_OFFSET,
                        IPV6_ADDRESS_OFFSET + 16,
                    )
                else -> return
            }
        val socket = context.getLong(128)
        connections.remove(socket)?.let { previous ->
            previous.closed = true
            if (previous.calls == 0) disconnected(previous)
        }
        require(connections.size < 1024) { "Too many simultaneous client sockets." }
        connections[socket] = Connection(socket, ++sequence, InetSocketAddress(InetAddress.getByAddress(bytes), port))
    }

    private fun initializing(state: ThreadState) {
        check(state.pending == null && state.initialization == null)
        val context = state.context
        val seed =
            ByteBuffer
                .wrap(
                    read(context.getLong(136), ISAAC_SEED_WORDS * Int.SIZE_BYTES),
                ).order(ByteOrder.LITTLE_ENDIAN)
        val stack = context.getLong(152)
        state.initialization = Initialization(context.getLong(128), IntArray(ISAAC_SEED_WORDS) { seed.int }, stack)
        context.setLong(88, long(stack))
        context.setLong(112, 0x55)
    }

    private fun initialized(state: ThreadState) {
        val value = checkNotNull(state.initialization)
        check(state.context.getLong(152) == value.stack + 8) { "Cipher return stack mismatch." }
        reader.initialized(value.seed, read(value.address, NATIVE_ISAAC_STATE_BYTES))
        state.initialization = null
        if (reader.captureOnLoginRequest) {
            connections.values.filter { it.loginAssociated && !it.captured && !it.ended }.forEach { connection ->
                if (reader.captureReady(connection.id)) capture(connection, state)
            }
        }
        state.context.setLong(88, idleAddress())
        state.context.setLong(112, idleControl())
    }

    private fun disconnected(connection: Connection) {
        if (connection.ended) return
        connection.ended = true
        awaitingInitialization.remove(connection.id)
        reader.disconnected(connection.id)
        if (connection.game == true) publish(ObservationEvent.Disconnected(connection.id))
    }

    private fun markReady() {
        if (ready) return
        ready = true
        mailbox.publish(
            EventMailbox.Item.Status(
                ObservationStatus.READY,
                "Traffic capture is connected and will start when you log in.",
            ),
        )
    }

    private fun arm(state: ThreadState) {
        state.load()
        // Another thread can already have an exception queued. Preserve its
        // status and breakpoint addresses until that event has been handled.
        if (state.original != null && state.context.getLong(104) and 15 != 0L) return
        if (state.original == null) {
            check(state.context.getLong(112) and 0xff == 0L) { "Client already has hardware breakpoints." }
            state.original = longArrayOf(72, 80, 88, 96, 112).map { state.context.getLong(it) }.toLongArray()
        }
        val address = addresses ?: return
        val idle = idleAddress()
        val control = idleControl()
        // Keep reading the live context: Windows can restore a new thread's initial
        // context after attachment. Skip only a write that would leave it unchanged.
        if (state.context.getLong(72) == address[0] &&
            state.context.getLong(80) == address[1] &&
            state.context.getLong(96) == address[2] &&
            state.context.getLong(88) == idle &&
            state.context.getLong(112) and DEBUG_CONTROL_FIXED_BIT.inv() == control
        ) {
            return
        }
        state.context.setLong(72, address[0])
        state.context.setLong(80, address[1])
        state.context.setLong(96, address[2])
        state.context.setLong(88, idle)
        state.context.setLong(104, 0)
        state.context.setLong(112, control)
        state.apply()
    }

    private fun restore() {
        var failure: Exception? = null
        for (state in threads.values) {
            val original = state.original ?: continue
            try {
                state.load()
                longArrayOf(72, 80, 88, 96, 112).forEachIndexed {
                    index,
                    offset,
                    ->
                    state.context.setLong(offset, original[index])
                }
                state.context.setLong(104, 0)
                state.apply()
            } catch (error: Exception) {
                failure = error
            }
        }
        if (failure != null) throw failure
    }

    private fun entered(
        state: ThreadState,
        hits: Int,
    ) {
        check(state.pending == null) { "Nested observed socket calls are unsupported." }
        val context = state.context
        val operation =
            if (hits and 1 != 0) {
                SEND
            } else if (hits and 2 != 0) {
                RECEIVE
            } else {
                CLOSE
            }
        val socket = context.getLong(128)
        val connection =
            if (operation == CLOSE) {
                connections[socket]
            } else {
                connections.getOrPut(socket) {
                    require(connections.size < 1024) { "Too many simultaneous client sockets." }
                    Connection(socket, ++sequence)
                }
            }
        // A game stream is enrolled by its first outgoing handshake. Existing or unrelated
        // sockets need no return breakpoint, buffer copy, or completion handling.
        if (operation == RECEIVE && connection?.game != true || operation == SEND && connection?.game == false) return
        val stack = context.getLong(152)
        var transferred = 0L
        var flags = 0
        var asynchronous = false
        var receiveFlags = 0L
        val buffers =
            if (operation == CLOSE) {
                emptyList()
            } else if (reader.networkApi == "wsa") {
                val count = context.getInt(184)
                require(count in 1..1024) { "Invalid socket buffer count." }
                val descriptors = read(context.getLong(136), count * 16)
                val values =
                    ByteBuffer
                        .wrap(descriptors)
                        .order(ByteOrder.LITTLE_ENDIAN)
                transferred = context.getLong(192)
                val arguments =
                    ByteBuffer
                        .wrap(read(stack + 40, 24))
                        .order(ByteOrder.LITTLE_ENDIAN)
                val flagArgument = arguments.long
                val overlapped = arguments.long
                val completion = arguments.long
                asynchronous = overlapped != 0L || completion != 0L
                if (operation == SEND) flags = flagArgument.toInt() else receiveFlags = flagArgument
                List(count) { Buffer(values.getLong(it * 16 + 8), values.getInt(it * 16)) }
            } else {
                flags = context.getInt(192)
                listOf(Buffer(context.getLong(136), context.getInt(184)))
            }
        val length =
            buffers.sumOf {
                require(it.length >= 0)
                it.length.toLong()
            }
        require(length <= 16 * 1024 * 1024) { "Unexpected socket transfer size." }
        if (operation == SEND && connection != null && connection.game == null && length > 0) {
            val first = buffers.first { it.length > 0 }
            connection.game = read(first.address, 1)[0].toInt() and 255 == 14
            if (connection.game == false) {
                connection.sent.reset()
            } else if (initializationAddress != 0L) {
                check(awaitingInitialization.isEmpty()) { "Overlapping native game logins are unsupported." }
                reader.loginStarted(connection.id)
                awaitingInitialization.add(connection.id)
                refreshIdleThreads(state)
            }
        }
        if (operation == SEND && connection?.game == false) return
        if (operation != CLOSE && reader.networkApi == "wsa") {
            require(!asynchronous && transferred != 0L) { "Asynchronous game socket transfers are unsupported." }
            if (operation == RECEIVE) flags = integer(receiveFlags)
        }
        require(flags and 1 == 0) { "Out-of-band game socket traffic is unsupported." }
        val outgoing =
            if (operation == SEND &&
                connection?.game != false &&
                length > 0
            ) {
                readBuffers(buffers, length.toInt())
            } else {
                null
            }
        state.pending = Call(operation, connection, buffers, length.toInt(), flags, outgoing, stack, transferred)
        connection?.let { it.calls++ }
        context.setLong(88, long(stack))
        context.setLong(112, 0x55)
    }

    private fun returned(state: ThreadState) {
        val call = checkNotNull(state.pending) { "Unmatched socket return." }
        state.pending = null
        val context = state.context
        require(context.getLong(152) == call.stack + 8) { "Socket return stack mismatch." }
        var result = context.getInt(120)
        if (call.transferred != 0L) {
            result =
                when (result) {
                    0 -> integer(call.transferred)
                    -1 -> -1
                    else -> throw IOException("Unexpected Winsock return status.")
                }
        }
        val connection = call.connection
        if (connection != null) {
            connection.calls--
            if (call.operation == CLOSE && result == 0) {
                connection.closed = true
                connections.remove(connection.socket, connection)
            } else if (call.operation != CLOSE &&
                result > 0 &&
                connection.game != false &&
                !connection.ended &&
                !(call.operation == RECEIVE && call.flags and 2 != 0)
            ) {
                require(result <= call.length) { "Socket transfer exceeds its buffer." }
                val payload =
                    if (call.operation ==
                        SEND
                    ) {
                        checkNotNull(call.outgoing).copyOf(result)
                    } else {
                        readBuffers(call.buffers, result)
                    }
                if (!connection.loginAssociated &&
                    call.operation == SEND &&
                    connection.sent.size() == 1 &&
                    payload.isNotEmpty() &&
                    (payload[0].toInt() and 255) in reader.loginRequestTypes
                ) {
                    reader.loginSent(connection.id, connection.endpoint, connection.serverPrefixBytes)
                    connection.loginAssociated = true
                    if (reader.captureOnLoginRequest && reader.captureReady(connection.id)) capture(connection, state)
                }
                if (!connection.captured &&
                    call.operation == SEND
                ) {
                    connection.sent.write(
                        payload,
                        0,
                        minOf(
                            payload.size,
                            16 - connection.sent.size(),
                        ),
                    )
                }
                // Capture at the first success byte, before JNI can deliver it to Java. Waiting
                // for all success metadata would race token/opcode ISAAC consumption.
                if (!reader.captureOnLoginRequest &&
                    !connection.captured &&
                    call.operation == RECEIVE &&
                    connection.login.beforeDelivery(payload)
                ) {
                    val sent = connection.sent.toByteArray()
                    require(sent.size >= 8 && sent[0].toInt() == 14 && sent[1].toInt() in listOf(16, 18)) {
                        "Unexpected pre-login connection."
                    }
                    capture(connection, state)
                }
                if (connection.login.rejected && awaitingInitialization.remove(connection.id)) {
                    refreshIdleThreads(state)
                }
                if (!connection.loginAssociated && call.operation == RECEIVE) {
                    require(connection.serverPrefixBytes <= 4 * 1024 * 1024 - payload.size)
                    connection.serverPrefixBytes += payload.size
                }
                if (connection.game ==
                    true
                ) {
                    publish(
                        ObservationEvent.Bytes(
                            connection.id,
                            if (call.operation ==
                                SEND
                            ) {
                                TrafficDirection.CLIENT_TO_SERVER
                            } else {
                                TrafficDirection.SERVER_TO_CLIENT
                            },
                            payload,
                        ),
                    )
                }
            }
            if (call.operation == RECEIVE && result == 0 && connection.game == true) {
                connection.closed = true
                connections.remove(connection.socket, connection)
            }
            if (call.operation == SEND && result <= 0 && connection.sent.size() == 0) {
                connection.game = null
                if (awaitingInitialization.remove(connection.id)) refreshIdleThreads(state)
            }
            if (connection.closed && connection.calls == 0 && !connection.ended) {
                val wasAwaitingInitialization = connection.id in awaitingInitialization
                disconnected(connection)
                if (wasAwaitingInitialization) refreshIdleThreads(state)
            }
        }
        context.setLong(88, idleAddress())
        context.setLong(112, idleControl())
    }

    private fun capture(
        connection: Connection,
        state: ThreadState,
    ) {
        val snapshot = reader.capture(connection.id)
        if (awaitingInitialization.remove(connection.id)) refreshIdleThreads(state)
        connection.captured = true
        mailbox.publish(
            EventMailbox.Item.Event(ObservationEvent.Login(connection.id, snapshot)) { reader.validate(snapshot) },
        )
    }

    private fun publish(event: ObservationEvent) = mailbox.publish(EventMailbox.Item.Event(event))

    private fun readBuffers(
        buffers: List<Buffer>,
        length: Int,
    ): ByteArray {
        val bytes = ByteArray(length)
        var offset = 0
        for (buffer in buffers) {
            val take = minOf(buffer.length, length - offset)
            if (take > 0) read(buffer.address, take).copyInto(bytes, offset)
            offset += take
            if (offset == length) break
        }
        require(offset == length) { "Socket buffers are incomplete." }
        return bytes
    }

    private fun read(
        address: Long,
        length: Int,
    ): ByteArray =
        Memory(length.toLong()).use { buffer ->
            val actual = LongByReference()
            WindowsApi.check(
                kernel.ReadProcessMemory(checkNotNull(process), Pointer(address), buffer, length.toLong(), actual),
                "ReadProcessMemory",
            )
            require(actual.value == length.toLong()) { "Incomplete client memory read." }
            buffer.getByteArray(0, length)
        }

    private fun integer(address: Long): Int =
        ByteBuffer
            .wrap(read(address, 4))
            .order(ByteOrder.LITTLE_ENDIAN)
            .int

    private fun long(address: Long): Long =
        ByteBuffer
            .wrap(read(address, 8))
            .order(ByteOrder.LITTLE_ENDIAN)
            .long

    override fun close() {
        stopping.set(true)
    }

    internal companion object {
        private const val PROCESS_CAPTURE_ACCESS = 0x10043a // Existing capture rights plus SYNCHRONIZE for exit checks.
        private const val STARTUP_POLL_MILLIS = 100L
        private const val STARTUP_TIMEOUT_MINUTES = 2L
        private const val MODULES_64_BIT = 2
        private const val PARTIAL_COPY = 299
        private const val PROCESS_EXITED = 0
        private const val PROCESS_RUNNING = 258
        private const val CONNECT_INDEX = 3
        private const val EXCEPTION_ADDRESS_OFFSET = 32L
        private const val MAX_INITIALIZATION_PREFIX_BYTES = 256
        private const val MAX_SOCKET_ADDRESS_BYTES = 128
        private const val AF_INET = 2
        private const val AF_INET6 = 23
        private const val IPV4_ADDRESS_BYTES = 16
        private const val IPV6_ADDRESS_BYTES = 28
        private const val IPV4_ADDRESS_OFFSET = 4
        private const val IPV6_ADDRESS_OFFSET = 8
        private const val ISAAC_SEED_WORDS = 4
        private const val NATIVE_ISAAC_STATE_BYTES = 0x810
        private const val SEND = 0
        private const val RECEIVE = 1
        private const val CLOSE = 2
        private const val CONTINUE = 0x10002
        private const val UNHANDLED = 0x80010001.toInt()
        private const val BREAK = 0x80000003.toInt()
        private const val STEP = 0x80000004.toInt()
        private const val DEBUG_CONTROL_FIXED_BIT = 0x400L // DR7 bit 10 reads as one on x86 hardware.
    }
}

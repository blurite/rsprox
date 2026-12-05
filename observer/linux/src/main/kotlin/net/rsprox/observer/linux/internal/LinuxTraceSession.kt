package net.rsprox.observer.linux.internal

import com.sun.jna.Memory
import net.rsprox.observer.linux.ElfImage
import net.rsprox.observer.linux.LinuxMemory
import net.rsprox.observer.linux.LinuxProcesses
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.nio.file.Path
import java.util.ArrayDeque
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.LockSupport
import net.rsprox.observer.linux.LinuxObservationProtocol as Protocol

/** All ptrace operations run on this helper's original tracing thread. */
internal class LinuxTraceSession(
    private val pid: Int,
    private val startTicks: Long,
    private val networkApi: String,
    private val pipe: ObserverPipe,
    private val initializationRva: Long = 0,
    private val initializationPrefix: ByteArray = byteArrayOf(),
) : AutoCloseable {
    private class ThreadState(
        var original: LongArray? = null,
    ) {
        var stopped = false
        var signal = 0
        var pending: Call? = null
        var initialization: Initialization? = null
    }

    private data class Initialization(
        val address: Long,
        val seed: IntArray,
        val stack: Long,
    )

    private class Connection(
        val fd: Int,
        val id: Long,
        val endpoint: InetSocketAddress? = null,
    ) {
        var game: Boolean? = null
        val probe = LoginResponseProbe()
        var captured = false
        var calls = 0
        var closed = false
        var ended = false
        val sent = ByteArrayOutputStream(16)
        var loginAssociated = false
        var serverPrefixBytes = 0
    }

    private data class Call(
        val operation: Int,
        val connection: Connection,
        val buffer: Long,
        val length: Int,
        val flags: Int,
        val outgoing: ByteArray?,
        val stack: Long,
    )

    private val threads = LinkedHashMap<Int, ThreadState>()
    private val inherited = HashMap<Int, LongArray>()
    private val deferred = ArrayDeque<LinuxApi.Event>()
    private val connections = HashMap<Int, Connection>()
    private var sequence = 0L
    private var addresses = LongArray(BREAKPOINT_COUNT)
    private var initialOriginal: LongArray? = null
    private val native = networkApi == "native-rs3"
    private var initializationAddress = 0L
    private val nativeContext = NativeCipherContext()
    private var awaitingInitialization: Connection? = null

    fun run() {
        require(System.getProperty("os.name") == "Linux" && System.getProperty("os.arch") in setOf("amd64", "x86_64"))
        val process = LinuxProcesses.inspect(pid)
        require(process.startTicks == startTicks) { "Client process identity changed." }
        require(process.uid == LinuxMemory.uid()) { "The client and RSProx must run as the same user." }
        require(pid.toLong() != ProcessHandle.current().pid())
        val status = Files.readString(Path.of("/proc/$pid/status"))
        require(
            status
                .lineSequence()
                .first { it.startsWith("TracerPid:") }
                .substringAfter(':')
                .trim() == "0",
        ) {
            "Another debugger is already attached to this client."
        }
        require(
            status
                .lineSequence()
                .first { it.startsWith("State:") }
                .substringAfter(':')
                .trim()
                .first() !in "Tt",
        ) {
            "The client is already suspended."
        }
        val names =
            if (networkApi !=
                "nio"
            ) {
                listOf("send", "recv", "connect", "close")
            } else {
                listOf("write", "read", "connect", "close")
            }
        require(networkApi in setOf("classic", "nio", "native-rs3")) { "Unsupported Linux socket implementation." }
        if (native) {
            require(initializationRva > 0 && initializationPrefix.size in 1..64)
            initializationAddress = LinuxProcesses.executableBase(pid) + initializationRva
            require(
                LinuxMemory
                    .read(
                        pid,
                        initializationAddress,
                        initializationPrefix.size,
                    ).contentEquals(initializationPrefix),
            ) {
                "The running executable differs from the analyzed Linux client."
            }
        }
        val module = LinuxProcesses.module(pid, "libc.so.6")
        val symbols = ElfImage.symbols(module.path) { it in names }
        addresses =
            names
                .map {
                    module.base +
                        checkNotNull(
                            symbols[it],
                        ) { "Linux socket function $it is unavailable." }
                }.toLongArray()
        // Check memory permissions before suspending any thread.
        LinuxMemory.read(pid, module.base, 16)
        attach()
        pipe.ready()
        while (threads.isNotEmpty() && !pipe.stopping.get()) {
            val event =
                if (deferred.isNotEmpty()) {
                    deferred.removeFirst()
                } else {
                    waitEvent(
                        deadlineMillis(EVENT_WAIT_MILLIS),
                        true,
                    )
                }
            if (event != null) dispatch(event)
        }
    }

    private fun attach() {
        val tids =
            Files.list(Path.of("/proc/$pid/task")).use {
                paths ->
                paths.map { it.fileName.toString().toInt() }.toArray().map { it as Int }
            }
        for (tid in tids) {
            try {
                LinuxApi.trace(LinuxApi.SEIZE, tid, data = LinuxApi.TRACE_CLONE)
                threads[tid] = ThreadState()
            } catch (error: LinuxApi.Failure) {
                if (error.code != LinuxApi.ESRCH) throw error
            }
        }
        require(threads.isNotEmpty()) { "Client exited before observation could attach." }
        threads.keys.toList().forEach(::interrupt)
        val deadline = deadlineMillis(ATTACH_TIMEOUT_MILLIS)
        while (threads.values.any { !it.stopped }) {
            val event = waitEvent(deadline, false) ?: throw IOException("Client threads did not stop for attachment.")
            remember(event)
            if (event.stopped && event.kind == LinuxApi.EVENT_CLONE) child(event)
        }
        // No client thread runs with a partially installed breakpoint set.
        threads.keys.toList().forEach { tid -> arm(tid, inherited[tid]) }
        threads.keys.toList().forEach { tid -> resume(tid, threads.getValue(tid).signal) }
    }

    private fun remember(event: LinuxApi.Event) {
        if (!event.stopped) {
            val state = threads.remove(event.tid)
            if (state?.pending != null || state?.initialization != null) {
                throw LinuxCaptureLossException("A client thread exited during a captured call.")
            }
            return
        }
        val state = threads.getOrPut(event.tid) { ThreadState() }
        state.stopped = true
        if (event.kind == 0 && event.signal != LinuxApi.SIGTRAP) state.signal = event.signal
    }

    private fun child(event: LinuxApi.Event) {
        Memory(Long.SIZE_BYTES.toLong()).use { result ->
            LinuxApi.traceMemory(LinuxApi.GETEVENTMSG, event.tid, result)
            val tid = result.getLong(0).toInt()
            val original = threads[event.tid]?.original ?: initialOriginal
            if (original != null) inherited[tid] = original.copyOf()
            threads.putIfAbsent(tid, ThreadState())
        }
    }

    private fun arm(
        tid: Int,
        ancestor: LongArray? = null,
    ) {
        val state = threads.getValue(tid)
        check(state.stopped)
        val original = originalRegisters(tid)
        state.original = original
        if (ancestor == null) {
            require(
                original[CONTROL_REGISTER] and ALL_BREAKPOINT_ENABLE_BITS == 0L,
            ) { "Client hardware breakpoints are already in use." }
            initialOriginal = original.copyOf()
        } else {
            require(original[0] == 0L || original[0] == addresses[0]) { "Client debug registers changed unexpectedly." }
            state.original = ancestor.copyOf()
        }
        LinuxApi.debugRegister(tid, CONTROL_REGISTER, 0)
        addresses.forEachIndexed { index, address ->
            LinuxApi.debugRegister(tid, index, if (index == RETURN_SLOT) idleAddress() else address)
        }
        LinuxApi.debugRegister(tid, STATUS_REGISTER, 0)
        LinuxApi.debugRegister(tid, CONTROL_REGISTER, ENABLED_BREAKPOINTS)
    }

    private fun dispatch(event: LinuxApi.Event) {
        remember(event)
        if (!event.stopped) return
        val state = threads.getValue(event.tid)
        when {
            event.kind == LinuxApi.EVENT_CLONE -> {
                child(event)
                resume(event.tid)
            }
            event.kind == LinuxApi.EVENT_STOP -> {
                if (state.original == null) {
                    arm(event.tid, inherited.remove(event.tid) ?: initialOriginal)
                    resume(event.tid)
                } else if (event.signal == LinuxApi.SIGTRAP) {
                    resume(event.tid)
                } else {
                    state.signal = event.signal
                    LinuxApi.trace(LinuxApi.LISTEN, event.tid)
                    state.stopped = false
                }
            }
            event.signal != LinuxApi.SIGTRAP -> resume(event.tid, event.signal)
            else -> trap(event.tid, state)
        }
    }

    private fun trap(
        tid: Int,
        state: ThreadState,
    ) {
        val hits = LinuxApi.debugRegister(tid, STATUS_REGISTER).toInt() and BREAKPOINT_MASK
        if (hits == 0) {
            resume(tid, LinuxApi.SIGTRAP)
            return
        }
        LinuxApi.Registers().use { registers ->
            registers.load(tid)
            val pending = state.pending
            val initialization = state.initialization
            if (hits and RETURN_HIT != 0 && initialization != null) {
                require(
                    registers[LinuxApi.RSP] == initialization.stack + Long.SIZE_BYTES,
                ) { "Native cipher return stack mismatch." }
                nativeContext.initialized(
                    initialization.seed,
                    LinuxMemory.read(pid, initialization.address, NativeCipherContext.STATE_BYTES),
                )
                state.initialization = null
                awaitingInitialization?.let { maybeCaptureNative(tid, it) }
                LinuxApi.debugRegister(tid, RETURN_SLOT, idleAddress())
            } else if (hits and RETURN_HIT != 0 && pending != null) {
                require(
                    registers[LinuxApi.RSP] == pending.stack + Long.SIZE_BYTES,
                ) { "Unexpected Linux socket return stack." }
                returned(tid, pending, registers[LinuxApi.RAX])
                state.pending = null
                LinuxApi.debugRegister(tid, RETURN_SLOT, idleAddress())
            } else if (native && registers[LinuxApi.RIP] == initializationAddress) {
                if (awaitingInitialization != null) {
                    val seed =
                        ByteBuffer
                            .wrap(
                                LinuxMemory.read(
                                    pid,
                                    registers[LinuxApi.RSI],
                                    NativeCipherContext.SEED_WORDS * Int.SIZE_BYTES,
                                ),
                            ).order(ByteOrder.LITTLE_ENDIAN)
                    val stack = registers[LinuxApi.RSP]
                    state.initialization =
                        Initialization(
                            registers[LinuxApi.RDI],
                            IntArray(NativeCipherContext.SEED_WORDS) { seed.int },
                            stack,
                        )
                    LinuxApi.debugRegister(tid, RETURN_SLOT, word(stack))
                }
            } else {
                require(pending == null) { "Nested Linux socket transfers are unsupported." }
                // Another thread may have queued this hit before a shared slot was rearmed.
                val operation = addresses.indexOf(registers[LinuxApi.RIP])
                require(operation >= 0) { "Unexpected Linux hardware breakpoint address." }
                entered(tid, state, registers, operation)
            }
            LinuxApi.debugRegister(tid, STATUS_REGISTER, 0)
            registers[LinuxApi.EFLAGS] = registers[LinuxApi.EFLAGS] or LinuxApi.RESUME_FLAG
            registers.apply(tid)
        }
        resume(tid)
    }

    private fun entered(
        tid: Int,
        state: ThreadState,
        registers: LinuxApi.Registers,
        operation: Int,
    ) {
        require(operation in 0 until BREAKPOINT_COUNT)
        val fd = registers[LinuxApi.RDI].toInt()
        val connection =
            if (operation == CONNECT) {
                connections.remove(fd)?.let { previous ->
                    previous.closed = true
                    finish(previous)
                }
                Connection(fd, ++sequence, endpoint(registers)).also { connections[fd] = it }
            } else {
                connections[fd] ?: return
            }
        if (operation != CLOSE && operation != CONNECT && connection.game == false) return
        val transfer = operation == SEND || operation == RECEIVE
        val length = if (transfer) registers[LinuxApi.RDX] else 0L
        require(length in 0..Protocol.MAX_TRANSFER_BYTES.toLong()) { "Unsupported Linux transfer size." }
        val buffer = registers[LinuxApi.RSI]
        val outgoing = if (operation == SEND && length > 0) LinuxMemory.read(pid, buffer, length.toInt()) else null
        if (native && outgoing != null && connection.game == null) {
            connection.game = outgoing[0].toInt() and 255 == INIT_GAME_CONNECTION
            if (connection.game == true) {
                check(awaitingInitialization == null) { "Overlapping native game logins are unsupported." }
                nativeContext.clear()
                awaitingInitialization = connection
                refreshIdleThreads(tid)
            }
        }
        val flags = if (networkApi != "nio" && transfer) registers[LinuxApi.RCX].toInt() else 0
        require(flags and 1 == 0) { "Out-of-band game socket traffic is unsupported." }
        val stack = registers[LinuxApi.RSP]
        state.pending = Call(operation, connection, buffer, length.toInt(), flags, outgoing, stack)
        connection.calls++
        LinuxApi.debugRegister(tid, RETURN_SLOT, word(stack))
    }

    private fun returned(
        tid: Int,
        call: Call,
        result: Long,
    ) {
        val connection = call.connection
        try {
            if (call.operation == CLOSE && result == 0L) {
                connection.closed = true
                connections.remove(connection.fd, connection)
            } else if ((call.operation == SEND || call.operation == RECEIVE) && result > 0) {
                require(result <= call.length) { "Invalid Linux transfer completion size." }
                val bytes =
                    if (call.operation == SEND) {
                        checkNotNull(call.outgoing).copyOf(result.toInt())
                    } else {
                        LinuxMemory.read(pid, call.buffer, result.toInt())
                    }
                if (call.operation == SEND &&
                    connection.game == null
                ) {
                    connection.game = bytes[0].toInt() == INIT_GAME_CONNECTION
                }
                if (connection.game == true && !(call.operation == RECEIVE && call.flags and MSG_PEEK != 0)) {
                    if (native) {
                        if (call.operation == SEND) {
                            if (!connection.loginAssociated &&
                                connection.sent.size() == 1 &&
                                (bytes[0].toInt() and 255) in RS3_LOGIN_TYPES
                            ) {
                                connection.loginAssociated = true
                                maybeCaptureNative(tid, connection)
                            }
                            connection.sent.write(bytes, 0, minOf(bytes.size, 16 - connection.sent.size()))
                        } else if (!connection.loginAssociated) {
                            require(connection.serverPrefixBytes <= MAX_LOGIN_PREFIX_BYTES - bytes.size)
                            connection.serverPrefixBytes += bytes.size
                        }
                    } else if (call.operation == RECEIVE && !connection.captured && connection.probe.accepts(bytes)) {
                        capture(tid, connection)
                        connection.captured = true
                    }
                    pipe.bytes(connection.id, call.operation == RECEIVE, bytes)
                }
            } else if (call.operation == RECEIVE && result == 0L && connection.game == true) {
                connection.closed = true
                connections.remove(connection.fd, connection)
            }
            if (native && call.operation == SEND && result <= 0 && connection.sent.size() == 0) {
                connection.game = null
                if (awaitingInitialization === connection) {
                    awaitingInitialization = null
                    nativeContext.clear()
                    refreshIdleThreads(tid)
                }
            }
        } finally {
            connection.calls--
            finish(connection)
            if (native && connection.closed && awaitingInitialization === connection) {
                awaitingInitialization = null
                nativeContext.clear()
                refreshIdleThreads(tid)
            }
        }
    }

    private fun finish(connection: Connection) {
        if (connection.closed && connection.calls == 0 && !connection.ended) {
            connection.ended = true
            if (connection.game == true) pipe.disconnected(connection.id)
        }
    }

    private fun endpoint(registers: LinuxApi.Registers): InetSocketAddress? {
        val length = registers[LinuxApi.RDX]
        if (length !in 16L..128L) return null
        val address = LinuxMemory.read(pid, registers[LinuxApi.RSI], length.toInt())
        val family =
            ByteBuffer
                .wrap(address)
                .order(ByteOrder.LITTLE_ENDIAN)
                .short
                .toInt() and 65535
        val bytes =
            when {
                family == 2 -> address.copyOfRange(4, 8)
                family == 10 && length >= 28 -> address.copyOfRange(8, 24)
                else -> return null
            }
        val port = ((address[2].toInt() and 255) shl 8) or (address[3].toInt() and 255)
        return InetSocketAddress(InetAddress.getByAddress(bytes), port)
    }

    private fun idleAddress(): Long =
        if (awaitingInitialization !=
            null
        ) {
            initializationAddress
        } else {
            addresses[RETURN_SLOT]
        }

    private fun refreshIdleThreads(current: Int) =
        withStoppedThreads(current) {
            threads.forEach { (tid, state) ->
                if (tid != current && state.original != null && state.pending == null && state.initialization == null) {
                    LinuxApi.debugRegister(tid, RETURN_SLOT, idleAddress())
                }
            }
        }

    private fun maybeCaptureNative(
        tid: Int,
        connection: Connection,
    ) {
        if (connection.captured || !connection.loginAssociated || !nativeContext.ready) return
        require(awaitingInitialization === connection) { "Native initialization belongs to another connection." }
        pipe.capture(
            connection.id,
            checkNotNull(connection.endpoint),
            connection.serverPrefixBytes,
            nativeContext.take(),
        )
        connection.captured = true
        awaitingInitialization = null
        refreshIdleThreads(tid)
    }

    private fun capture(
        current: Int,
        connection: Connection,
    ) = withStoppedThreads(current) { pipe.capture(connection.id, connection.endpoint) }

    private fun withStoppedThreads(
        current: Int,
        action: () -> Unit,
    ) {
        val held = HashSet<Int>()
        try {
            threads.keys
                .toList()
                .filter { it != current && !threads.getValue(it).stopped }
                .forEach(::interrupt)
            val deadline = deadlineMillis(SNAPSHOT_STOP_TIMEOUT_MILLIS)
            while (threads.values.any { !it.stopped }) {
                val event =
                    waitEvent(deadline, false) ?: throw IOException("Client threads did not stop for cipher capture.")
                remember(event)
                if (!event.stopped) continue
                if (event.kind == LinuxApi.EVENT_STOP && event.signal == LinuxApi.SIGTRAP) {
                    held.add(event.tid)
                } else {
                    if (event.kind == LinuxApi.EVENT_CLONE) child(event)
                    deferred.add(event)
                }
            }
            action()
        } finally {
            held.forEach { tid -> if (threads[tid]?.stopped == true) resume(tid) }
        }
    }

    private fun waitEvent(
        deadline: Long,
        cancellable: Boolean,
    ): LinuxApi.Event? {
        while (System.nanoTime() < deadline) {
            if (cancellable && pipe.stopping.get()) return null
            LinuxApi.poll()?.let { return it }
            // JVM signal handlers may consume SIGCHLD; polling also bounds cancellation without
            // installing handlers or changing signals in the observed client.
            LockSupport.parkNanos(EVENT_POLL_NANOS)
        }
        return null
    }

    private fun interrupt(tid: Int) {
        try {
            LinuxApi.trace(LinuxApi.INTERRUPT, tid)
        } catch (error: LinuxApi.Failure) {
            if (error.code != LinuxApi.ESRCH) throw error
            threads.remove(tid)
        }
    }

    private fun resume(
        tid: Int,
        signal: Int = 0,
    ) {
        LinuxApi.trace(LinuxApi.CONT, tid, data = signal.toLong())
        threads.getValue(tid).apply {
            stopped = false
            this.signal = 0
        }
    }

    private fun word(address: Long): Long =
        ByteBuffer.wrap(LinuxMemory.read(pid, address, Long.SIZE_BYTES)).order(ByteOrder.LITTLE_ENDIAN).long

    override fun close() {
        threads.keys
            .toList()
            .filter { !threads.getValue(it).stopped }
            .forEach(::interrupt)
        while (threads.isNotEmpty()) {
            // Release stopped threads immediately; a thread in an uninterruptible kernel call
            // must not hold the rest of the application, or cause this tracer to exit early.
            for ((tid, state) in threads.toMap()) {
                if (!state.stopped) continue
                try {
                    val original = state.original ?: inherited[tid] ?: originalRegisters(tid)
                    LinuxApi.debugRegister(tid, CONTROL_REGISTER, 0)
                    for (index in listOf(
                        0,
                        1,
                        2,
                        3,
                        STATUS_REGISTER,
                    )) {
                        LinuxApi.debugRegister(tid, index, original[index])
                    }
                    LinuxApi.debugRegister(tid, CONTROL_REGISTER, original[CONTROL_REGISTER])
                    LinuxApi.trace(LinuxApi.DETACH, tid, data = state.signal.toLong())
                    threads.remove(tid)
                } catch (error: LinuxApi.Failure) {
                    if (error.code == LinuxApi.ESRCH) {
                        threads.remove(tid)
                    } else {
                        System.err.println("Retrying client thread $tid cleanup: ${error.message}")
                    }
                }
            }
            if (threads.isEmpty()) break
            waitEvent(deadlineMillis(DETACH_WAIT_MILLIS), false)?.let(::rememberForCleanup)
            threads.keys
                .toList()
                .filter { !threads.getValue(it).stopped }
                .forEach(::interrupt)
        }
    }

    private fun originalRegisters(tid: Int): LongArray =
        LongArray(DEBUG_REGISTER_COUNT) { index ->
            if (index == 4 ||
                index == 5
            ) {
                0
            } else {
                LinuxApi.debugRegister(tid, index)
            }
        }

    private fun rememberForCleanup(event: LinuxApi.Event) {
        if (!event.stopped) {
            threads.remove(event.tid)
            return
        }
        val state = threads.getOrPut(event.tid) { ThreadState(inherited[event.tid] ?: initialOriginal) }
        state.stopped = true
        if (event.kind == LinuxApi.EVENT_CLONE) child(event)
        if (event.kind == 0 && event.signal != LinuxApi.SIGTRAP) state.signal = event.signal
    }

    private fun deadlineMillis(milliseconds: Long): Long =
        System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(milliseconds)

    private companion object {
        const val SEND = 0
        const val RECEIVE = 1
        const val CONNECT = 2
        const val CLOSE = 3
        const val RETURN_SLOT = 2
        const val RETURN_HIT = 1 shl RETURN_SLOT
        const val BREAKPOINT_COUNT = 4
        const val DEBUG_REGISTER_COUNT = 8
        const val STATUS_REGISTER = 6
        const val CONTROL_REGISTER = 7
        const val BREAKPOINT_MASK = 15
        const val ENABLED_BREAKPOINTS = 0x55L
        const val ALL_BREAKPOINT_ENABLE_BITS = 0xffL
        const val MSG_PEEK = 2
        const val INIT_GAME_CONNECTION = 14
        val RS3_LOGIN_TYPES = setOf(16, 19)
        const val MAX_LOGIN_PREFIX_BYTES = 4 * 1024 * 1024
        const val EVENT_POLL_NANOS = 1_000_000L
        const val EVENT_WAIT_MILLIS = 20L
        const val ATTACH_TIMEOUT_MILLIS = 1000L
        const val SNAPSHOT_STOP_TIMEOUT_MILLIS = 300L
        const val DETACH_WAIT_MILLIS = 20L
    }
}

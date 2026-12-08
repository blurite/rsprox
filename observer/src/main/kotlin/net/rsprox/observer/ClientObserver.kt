package net.rsprox.observer

import com.sun.jna.Native
import net.rsprox.observer.internal.EventMailbox
import net.rsprox.observer.internal.NetworkObserver
import net.rsprox.observer.internal.linux.LinuxNetworkObserver
import net.rsprox.observer.internal.macos.MacNetworkObserver
import net.rsprox.observer.internal.windows.WindowsNetworkObserver
import net.rsprox.observer.linux.LinuxMemory
import net.rsprox.observer.linux.LinuxPermissionException
import net.rsprox.observer.linux.LinuxProcesses
import net.rsprox.observer.linux.LinuxPtracePolicy
import net.rsprox.observer.macos.MacPermissionException
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import java.util.logging.Level
import java.util.logging.Logger

/** Automatic discovery of independently launched clients. Closing never terminates a client. */
public class ClientObserver internal constructor(
    private val options: ObservationOptions,
    private val managed: ManagedClientRegistry,
    private val listeners: ObservationListenerFactory,
    private val discoveries: List<ProcessDiscovery>,
    private val createCapture: (
        ProcessIdentity,
        LoginCapture,
        EventMailbox,
        ObservationOptions,
    ) -> NetworkObserver = ::createNetworkObserver,
) : AutoCloseable {
    private val scanner =
        Executors.newSingleThreadScheduledExecutor {
            Thread(it, "Client discovery").apply {
                isDaemon =
                    true
            }
        }
    private val clients = ConcurrentHashMap<ProcessIdentity, ClientWorker>()
    private val closed = AtomicBoolean()
    private val discoveriesClosed = AtomicBoolean()

    init {
        scanner.scheduleWithFixedDelay({
            try {
                managed.prune(Instant.now())
                for (discovery in discoveries) {
                    if (closed.get()) break
                    val found =
                        try {
                            discovery.poll()
                        } catch (error: Exception) {
                            if (!closed.get()) logger.log(Level.WARNING, "Client discovery failed.", error)
                            continue
                        }
                    for (process in found) {
                        synchronized(clients) {
                            if (!closed.get() &&
                                !clients.containsKey(process.client.identity) &&
                                !managed.owns(process.client.identity, process.parentPid)
                            ) {
                                val worker = ClientWorker(process)
                                clients[process.client.identity] = worker
                                worker.start()
                            }
                        }
                    }
                }
            } catch (error: Exception) {
                if (!closed.get()) logger.log(Level.WARNING, "Client discovery failed.", error)
            } finally {
                if (closed.get()) closeDiscoveries()
            }
        }, 0, options.pollMillis, TimeUnit.MILLISECONDS)
    }

    private inner class ClientWorker(
        private val process: ObservedProcess,
    ) {
        private val stopped = AtomicBoolean()
        private val remainingThreads = AtomicInteger(2)
        private val failure = AtomicReference<ObservationDiagnostic>()
        private val mailbox = EventMailbox(options.maximumBufferedBytes)

        @Volatile private var reader: LoginCapture? = null

        @Volatile private var debugger: NetworkObserver? = null
        private val backend =
            Thread(::observe, "Client observer ${process.client.identity.pid}").apply {
                isDaemon =
                    true
            }
        private val consumer =
            Thread(::consume, "Client decoder ${process.client.identity.pid}").apply {
                isDaemon =
                    true
            }

        fun start() {
            consumer.start()
            backend.start()
        }

        private fun consume() {
            var listener: ObservationListener? = null
            try {
                listener = listeners.create(process.client, ::stop)
                val connections = LinkedHashSet<Long>()
                while (true) {
                    when (val item = mailbox.take() ?: break) {
                        is EventMailbox.Item.Diagnostic -> listener.diagnostic(item.diagnostic)
                        is EventMailbox.Item.Status -> listener.status(item.status, item.message)
                        is EventMailbox.Item.Recovering -> {
                            // A fresh capture can reuse connection IDs. Finish the previous attempt first.
                            for (connection in connections) listener.event(ObservationEvent.Disconnected(connection))
                            connections.clear()
                            listener.diagnostic(item.diagnostic)
                            listener.status(ObservationStatus.WAITING_FOR_LOGIN_SCREEN, item.message)
                        }
                        is EventMailbox.Item.Event -> {
                            when (val event = item.event) {
                                is ObservationEvent.Login -> {
                                    try {
                                        item.validateLogin?.invoke()
                                    } catch (error: Exception) {
                                        throw ObservationException(
                                            ObservationFailureKind.LOGIN_CONTEXT,
                                            ObservationStage.RECOVERING_LOGIN,
                                            error,
                                        )
                                    }
                                    connections.add(event.connection)
                                }
                                is ObservationEvent.Bytes -> connections.add(event.connection)
                                is ObservationEvent.Disconnected -> connections.remove(event.connection)
                            }
                            listener.event(item.event)
                        }
                    }
                }
            } catch (error: Exception) {
                logger.log(Level.WARNING, "Observed session failed for PID ${process.client.identity.pid}.", error)
                try {
                    if (!stopped.get()) {
                        val diagnostic =
                            failure.get() ?: ObservationDiagnostic.from(error, ObservationStage.DECODING_SESSION)
                        listener?.diagnostic(diagnostic)
                        listener?.status(
                            ObservationStatus.FAILED,
                            "${diagnostic.kind.summary} ${diagnostic.kind.nextStep}",
                        )
                    }
                } catch (
                    _: Exception,
                ) {
                }
            } finally {
                stop()
                try {
                    listener?.close()
                } catch (
                    error: Exception,
                ) {
                    logger.log(Level.WARNING, "Observed session cleanup failed.", error)
                } finally {
                    threadFinished()
                }
            }
        }

        private fun observe() {
            var stage = ObservationStage.PREPARING_CLIENT
            try {
                status(ObservationStatus.PREPARING, "Connecting traffic capture to ${process.client.type.displayName}.")
                while (!stopped.get()) {
                    stage = ObservationStage.PREPARING_CLIENT
                    val prepared = prepareWhenAllowed() ?: return
                    stage = ObservationStage.CAPTURING_TRAFFIC
                    val loginFailure =
                        try {
                            prepared.use { memory -> observeOnce(memory) }
                        } finally {
                            reader = null
                        }
                    if (stopped.get()) return
                    if (loginFailure == null) break
                    logger.log(
                        Level.WARNING,
                        "Missed a login for PID ${process.client.identity.pid}; restarting capture.",
                        loginFailure,
                    )
                    mailbox.publish(
                        EventMailbox.Item.Recovering(
                            ObservationDiagnostic.from(loginFailure, stage),
                            "This login could not be recorded. Return to the login screen and wait for capture readiness.",
                        ),
                    )
                    if (!waitToRetryLogin()) {
                        if (!stopped.get()) status(ObservationStatus.STOPPED, "The client has closed.")
                        return
                    }
                }
                if (!stopped.get()) status(ObservationStatus.STOPPED, "Observation stopped.")
            } catch (error: Exception) {
                if (!stopped.get()) {
                    logger.log(Level.WARNING, "Observation failed for PID ${process.client.identity.pid}.", error)
                    try {
                        val diagnostic = ObservationDiagnostic.from(error, stage)
                        failure.compareAndSet(null, diagnostic)
                        mailbox.fail(checkNotNull(failure.get()))
                    } catch (
                        _: Exception,
                    ) {
                    }
                }
            } finally {
                debugger = null
                mailbox.finish()
                threadFinished()
            }
        }

        private fun observeOnce(memory: LoginCapture): ObservationException? {
            reader = memory
            if (stopped.get()) return null
            try {
                createCapture(process.client.identity, memory, mailbox, options).use { capture ->
                    debugger = capture
                    if (stopped.get()) return null
                    try {
                        capture.run()
                    } catch (error: ObservationException) {
                        if (error.kind != ObservationFailureKind.LOGIN_CONTEXT ||
                            error.stage != ObservationStage.RECOVERING_LOGIN
                        ) {
                            throw error
                        }
                        return error
                    }
                }
            } finally {
                debugger = null
            }
            return null
        }

        private fun threadFinished() {
            if (remainingThreads.decrementAndGet() == 0) {
                synchronized(clients) { clients.remove(process.client.identity, this) }
            }
        }

        private fun prepareWhenAllowed(): LoginCapture? {
            var waitingForLoginScreen = false
            while (!stopped.get()) {
                try {
                    val prepared = process.prepare(options)
                    if (prepared == null) {
                        status(
                            ObservationStatus.UNAVAILABLE,
                            "RSProx detected this client. Capture is unavailable on this platform.",
                        )
                    }
                    return prepared
                } catch (error: ObservationException) {
                    if (error.kind == ObservationFailureKind.PREPARATION &&
                        error.stage == ObservationStage.STARTING_READER
                    ) {
                        status(ObservationStatus.PREPARING, "Waiting for the client to finish starting before capture.")
                        if (!waitToRetryLogin()) {
                            if (!stopped.get()) status(ObservationStatus.STOPPED, "The client has closed.")
                            return null
                        }
                        continue
                    }
                    // The JVM reader reports this pair when preparation needs the client at its login screen.
                    if (error.kind != ObservationFailureKind.LOGIN_CONTEXT ||
                        error.stage != ObservationStage.STARTING_READER
                    ) {
                        throw error
                    }
                    if (!waitingForLoginScreen) {
                        diagnostic(error)
                        status(
                            ObservationStatus.WAITING_FOR_LOGIN_SCREEN,
                            "Return to the login screen so RSProx can prepare for the next login.",
                        )
                        waitingForLoginScreen = true
                    }
                    if (!waitToRetryLogin()) {
                        if (!stopped.get()) status(ObservationStatus.STOPPED, "The client has closed.")
                        return null
                    }
                } catch (error: MacPermissionException) {
                    diagnostic(error)
                    status(ObservationStatus.PERMISSION_REQUIRED, error.message.orEmpty())
                    Thread.sleep(PERMISSION_RETRY_MILLIS)
                    val identity = process.client.identity
                    if (ProcessHandle
                            .of(identity.pid)
                            .map { it.isAlive }
                            .orElse(false)
                            .not()
                    ) {
                        return null
                    }
                } catch (error: LinuxPermissionException) {
                    diagnostic(error)
                    if (error.ptraceScope !in
                        setOf(LinuxPtracePolicy.RESTRICTED, LinuxPtracePolicy.ADMIN_ONLY)
                    ) {
                        throw error
                    }
                    status(ObservationStatus.PERMISSION_REQUIRED, error.message.orEmpty())
                    if (!waitForLinuxPermission()) return null
                    status(
                        ObservationStatus.PREPARING,
                        "Access granted. Preparing capture; keep the client at its login screen.",
                    )
                }
            }
            return null
        }

        private fun waitToRetryLogin(): Boolean {
            if (stopped.get()) return false
            Thread.sleep(LOGIN_RETRY_MILLIS)
            return !stopped.get() && ProcessHandle.of(process.client.identity.pid).map { it.isAlive }.orElse(false)
        }

        private fun waitForLinuxPermission(): Boolean {
            while (!stopped.get()) {
                Thread.sleep(PERMISSION_RETRY_MILLIS)
                val identity = process.client.identity
                val handle = ProcessHandle.of(identity.pid).orElse(null)
                if (handle == null ||
                    !handle.isAlive ||
                    handle.info().startInstant().orElse(null) != identity.startedAt
                ) {
                    status(ObservationStatus.STOPPED, "The client has closed.")
                    return false
                }
                try {
                    val pid = identity.pid.toInt()
                    val address =
                        if (process.client.type in setOf(ObservedClientType.RUNELITE, ObservedClientType.HDOS)) {
                            LinuxProcesses.module(pid, "libjvm.so").base
                        } else {
                            LinuxProcesses.executableBase(pid)
                        }
                    LinuxMemory.read(pid, address, 16)
                    return true
                } catch (error: LinuxPermissionException) {
                    if (error.ptraceScope !in
                        setOf(LinuxPtracePolicy.RESTRICTED, LinuxPtracePolicy.ADMIN_ONLY)
                    ) {
                        throw error
                    }
                }
            }
            return false
        }

        private fun status(
            status: ObservationStatus,
            message: String,
        ) = mailbox.publish(EventMailbox.Item.Status(status, message))

        private fun diagnostic(error: Throwable) =
            mailbox.publish(
                EventMailbox.Item.Diagnostic(ObservationDiagnostic.from(error, ObservationStage.PREPARING_CLIENT)),
            )

        fun stop() {
            if (!stopped.compareAndSet(false, true)) return
            try {
                debugger?.close()
            } catch (error: Exception) {
                logger.log(Level.WARNING, "Client capture cleanup failed.", error)
            } finally {
                try {
                    // Interrupt preparation, never an attached debug loop: it owns register restoration.
                    if (debugger == null) {
                        backend.interrupt()
                        reader?.close()
                    }
                } catch (error: Exception) {
                    logger.log(Level.WARNING, "Client memory reader cleanup failed.", error)
                } finally {
                    mailbox.finish(discard = true)
                }
            }
        }

        fun awaitDetach() {
            if (Thread.currentThread() != backend) backend.join(BACKEND_CLOSE_MILLIS)
            if (Thread.currentThread() != consumer) consumer.join(SESSION_CLOSE_MILLIS)
            if (backend.isAlive || consumer.isAlive) {
                logger.warning("Client cleanup is still running for PID ${process.client.identity.pid}.")
            }
        }
    }

    override fun close() {
        val active =
            synchronized(clients) {
                if (!closed.compareAndSet(false, true)) return
                scanner.shutdownNow()
                clients.values.toList()
            }
        active.forEach { it.stop() }
        active.forEach { it.awaitDetach() }
        // Discovery handles belong to the scanner; serialize their cleanup with any last poll.
        if (scanner.awaitTermination(2, TimeUnit.SECONDS)) closeDiscoveries()
    }

    private fun closeDiscoveries() {
        if (!discoveriesClosed.compareAndSet(false, true)) return
        for (discovery in discoveries) {
            try {
                discovery.close()
            } catch (error: Exception) {
                logger.log(Level.WARNING, "Client discovery cleanup failed.", error)
            }
        }
    }

    public companion object {
        private const val PERMISSION_RETRY_MILLIS = 1000L
        private const val LOGIN_RETRY_MILLIS = 2000L
        private const val BACKEND_CLOSE_MILLIS = 1500L
        private const val SESSION_CLOSE_MILLIS = 6000L
        private val logger: Logger = Logger.getLogger(ClientObserver::class.java.name)

        private fun createNetworkObserver(
            identity: ProcessIdentity,
            memory: LoginCapture,
            mailbox: EventMailbox,
            options: ObservationOptions,
        ): NetworkObserver {
            val os = System.getProperty("os.name")
            return when {
                os.startsWith("Mac") -> MacNetworkObserver(identity, memory, mailbox, options)
                os == "Linux" -> LinuxNetworkObserver(identity, memory, mailbox, options)
                else -> WindowsNetworkObserver(identity, memory, mailbox)
            }
        }

        public fun start(
            options: ObservationOptions,
            managed: ManagedClientRegistry,
            listeners: ObservationListenerFactory,
            discoveries: List<() -> ProcessDiscovery>,
        ): ClientObserver? {
            val mac = System.getProperty("os.name").startsWith("Mac")
            val supported =
                mac || System.getProperty("os.name").startsWith("Windows") || System.getProperty("os.name") == "Linux"
            val architectures = if (mac) setOf("amd64", "x86_64", "aarch64", "arm64") else setOf("amd64", "x86_64")
            if (!supported || Native.POINTER_SIZE != 8 || System.getProperty("os.arch") !in architectures) {
                return null
            }
            val opened = ArrayList<ProcessDiscovery>()
            try {
                discoveries.forEach { opened.add(it()) }
                return ClientObserver(options, managed, listeners, opened)
            } catch (error: Exception) {
                opened.asReversed().forEach { runCatching { it.close() }.onFailure(error::addSuppressed) }
                throw error
            }
        }
    }
}

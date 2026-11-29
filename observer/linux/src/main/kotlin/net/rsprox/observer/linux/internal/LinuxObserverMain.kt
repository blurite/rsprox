package net.rsprox.observer.linux.internal

import kotlin.system.exitProcess

/** Isolated from the GUI: its control pipe requests cleanup if RSProx exits. */
public object LinuxObserverMain {
    @JvmStatic
    public fun main(args: Array<String>) {
        require(
            args.size == 4 || args.size == 6,
        ) { "Linux observer requires a process identity, socket API and buffer limit." }
        val pipe = ObserverPipe(args[3].toInt())
        var failure: Throwable? = null
        try {
            val initializationRva = args.getOrNull(4)?.toLong() ?: 0L
            val prefix =
                args.getOrNull(5)?.let { hex ->
                    require(hex.length in 2..128 && hex.length % 2 == 0)
                    ByteArray(hex.length / 2) { hex.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
                } ?: byteArrayOf()
            require((args[2] == "native-rs3") == (args.size == 6))
            LinuxTraceSession(
                args[0].toInt(),
                args[1].toLong(),
                args[2],
                pipe,
                initializationRva,
                prefix,
            ).use { it.run() }
        } catch (error: Throwable) {
            failure = error
            error.printStackTrace(System.err)
            if (!pipe.stopping.get()) runCatching { pipe.failed(error.message ?: "Linux observation failed.") }
        } finally {
            pipe.close()
        }
        exitProcess(if (failure == null || pipe.stopping.get()) 0 else 1)
    }
}

package net.rsprox.proxy.rs3

import com.github.michaelbull.logging.InlineLogger
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.cache.clientscript.RSProxArchiveClientScriptIndex
import net.rsprox.cache.rs3.Rs3Js5ConnectionInfo
import net.rsprox.cache.rs3.Rs3LiveCacheResolver
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import java.util.concurrent.FutureTask

/** Prepares transcript metadata while the launch worker prepares the executable. */
internal class Rs3LaunchData(
    info: Rs3Js5ConnectionInfo,
    private val listener: (Rs3LaunchProgress) -> Unit,
) {
    private var latest = Rs3LaunchProgress("Waiting to load packet definitions")
    private var showProgress = false
    private val task =
        FutureTask {
            val started = System.nanoTime()
            val resolver = Rs3LiveCacheResolver(info)
            val definitions =
                resolver.loadPacketDefinitions { stage, completed, total ->
                    update(Rs3LaunchProgress(stage, completed.toLong(), total.toLong()))
                }
            update(Rs3LaunchProgress("Loading script signatures"))
            val master = resolver.masterIndexSnapshot
            val scripts = RSProxArchiveClientScriptIndex.forRuneScape(info.revision, master).also { it.preload() }
            logger.info { "RS3 proxy data ready in ${(System.nanoTime() - started) / 1_000_000} ms" }
            Prepared(definitions, master, scripts)
        }.also(executor::execute)

    fun await(): Prepared {
        synchronized(this) {
            if (!task.isDone) {
                showProgress = true
                listener(latest)
            }
        }
        return try {
            task.get()
        } catch (failure: ExecutionException) {
            throw failure.cause ?: failure
        }
    }

    @Synchronized
    fun cancel() {
        showProgress = false
        task.cancel(true)
    }

    @Synchronized
    private fun update(progress: Rs3LaunchProgress) {
        latest = progress
        if (showProgress) listener(progress)
    }

    class Prepared(
        val definitions: Rs3PacketDefinitions,
        val masterIndex: ByteArray,
        val scripts: RSProxArchiveClientScriptIndex,
    )

    private companion object {
        val logger = InlineLogger()
        val executor =
            Executors.newFixedThreadPool(2) { task ->
                Thread(task, "rs3-launch-data").apply { isDaemon = true }
            }
    }
}

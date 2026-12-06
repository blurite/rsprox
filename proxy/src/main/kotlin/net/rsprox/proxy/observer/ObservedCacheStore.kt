package net.rsprox.proxy.observer

import net.rsprox.cache.Js5MasterIndex
import net.rsprox.observer.LoginSnapshot
import java.util.concurrent.atomic.AtomicBoolean

/** Shares cache/decoder backing resources across logins, world hops and observed clients. */
internal class ObservedCacheStore : AutoCloseable {
    private val caches = HashMap<Js5MasterIndex, ObservedCache>()
    private var users = 0
    private var closed = false

    internal class Lease(
        val cache: ObservedCache,
        private val release: () -> Unit,
    ) : AutoCloseable {
        private val closed = AtomicBoolean()

        override fun close() {
            if (closed.compareAndSet(false, true)) release()
        }
    }

    fun acquire(
        revision: Int,
        context: LoginSnapshot,
    ): Lease {
        val existing =
            synchronized(this) {
                check(!closed) { "Observed cache store is closed." }
                val masters = context.masterIndexes.map { Js5MasterIndex(revision, it) }.distinct()
                users++
                masters.singleOrNull()?.let(caches::get)
            }
        if (existing != null) return Lease(existing, ::release)

        // Resolving JS5/disk data must not hold the store lock or block shutdown.
        var candidate: ObservedCache? = null
        var dispose = false
        try {
            val resolved = ObservedCache.resolve(revision, context)
            candidate = resolved
            dispose = true
            val cache =
                synchronized(this) {
                    check(!closed) { "Observed cache store is closed." }
                    caches.getOrPut(resolved.master) { resolved }
                }
            dispose = false
            if (cache !== resolved) resolved.close()
            return Lease(cache, ::release)
        } catch (error: Exception) {
            if (dispose) runCatching { candidate?.close() }.onFailure(error::addSuppressed)
            runCatching(::release).onFailure(error::addSuppressed)
            throw error
        }
    }

    private fun release() {
        val resources =
            synchronized(this) {
                check(users > 0)
                users--
                drain()
            }
        closeResources(resources)
    }

    override fun close() {
        val resources =
            synchronized(this) {
                if (closed) return
                closed = true
                drain()
            }
        closeResources(resources)
    }

    /** Called under the store lock. Pending transcription leases defer shutdown cleanup. */
    private fun drain(): List<ObservedCache> {
        if (!closed || users != 0) return emptyList()
        return caches.values.toList().also { caches.clear() }
    }

    private fun closeResources(resources: List<ObservedCache>) {
        var failure: Exception? = null
        for (cache in resources) {
            try {
                cache.close()
            } catch (error: Exception) {
                if (failure == null) failure = error else failure.addSuppressed(error)
            }
        }
        failure?.let { throw it }
    }
}

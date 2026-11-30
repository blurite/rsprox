package net.rsprox.proxy.observer

import io.netty.buffer.ByteBuf
import net.rsprot.crypto.xtea.XteaKey
import net.rsprox.cache.Js5MasterIndex
import net.rsprox.cache.OldSchoolCache
import net.rsprox.cache.OldSchoolJs5Framing
import net.rsprox.cache.api.CacheProvider
import net.rsprox.cache.live.LiveConnectionInfo
import net.rsprox.cache.resolver.CacheResolver
import net.rsprox.cache.resolver.LiveCacheResolver
import net.rsprox.cache.store.ReplayDiskCacheProvider
import net.rsprox.cache.store.ReplayDiskCacheStore
import net.rsprox.cache.util.CacheGroupRequest
import net.rsprox.observer.LoginSnapshot
import java.io.IOException
import java.util.Base64

internal class ObservedCache private constructor(
    val master: Js5MasterIndex,
    resolver: CacheResolver,
    private val resource: AutoCloseable,
) : AutoCloseable {
    private val cache = OldSchoolCache(resolver, master)
    val provider: CacheProvider = CacheProvider { cache }

    fun wireMaster(): ByteArray {
        val prefix = OldSchoolJs5Framing.forRevision(master.revision).prefixSize
        return ByteArray(prefix + master.data.size).also {
            it[0] = 255.toByte()
            it[prefix - 1] = 255.toByte()
            master.data.copyInto(it, prefix)
        }
    }

    override fun close() = resource.close()

    companion object {
        fun resolve(
            revision: Int,
            context: LoginSnapshot,
        ): ObservedCache {
            val matches = ArrayList<ObservedCache>()
            try {
                for (bytes in context.masterIndexes.distinctBy {
                    Base64
                        .getEncoder()
                        .encodeToString(it)
                }) {
                    val master = Js5MasterIndex(revision, bytes)
                    if (context.worldHost.isNotEmpty()) {
                        val live =
                            LiveCacheResolver(
                                LiveConnectionInfo(
                                    context.worldHost,
                                    context.endpointPort,
                                    context.js5Revision ?: revision,
                                    XteaKey(IntArray(4)),
                                    master,
                                ),
                            )
                        var retained = false
                        try {
                            val response = live.get(master, 255, 255)
                            if (response != null) {
                                val actual =
                                    try {
                                        ByteArray(
                                            response.readableBytes(),
                                        ).also { response.getBytes(response.readerIndex(), it) }
                                    } finally {
                                        response.release()
                                    }
                                if (actual.contentEquals(bytes)) {
                                    matches += ObservedCache(master, live, live)
                                    retained = true
                                }
                            }
                        } finally {
                            if (!retained) live.close()
                        }
                        if (retained) continue
                    }
                    // The existing disk/archive provider also resolves caches for historical clients.
                    val store = ReplayDiskCacheProvider().get(master) ?: continue
                    var retained = false
                    try {
                        store.open()
                        matches += ObservedCache(master, StoreResolver(store), store)
                        retained = true
                    } finally {
                        if (!retained) store.close()
                    }
                }
                if (matches.size != 1) throw IOException("Cannot uniquely resolve the client's cache.")
                return matches.single().also { matches.clear() }
            } finally {
                matches.forEach { it.close() }
            }
        }
    }

    private class StoreResolver(
        private val store: ReplayDiskCacheStore,
    ) : CacheResolver {
        override fun get(
            masterIndex: Js5MasterIndex,
            archive: Int,
            group: Int,
        ): ByteBuf? = store.get(archive, group)

        override fun getBulk(
            masterIndex: Js5MasterIndex,
            requests: List<CacheGroupRequest>,
        ): Map<CacheGroupRequest, ByteBuf> =
            buildMap {
                for (request in requests) store.get(request.archive, request.group)?.let { put(request, it) }
            }
    }
}

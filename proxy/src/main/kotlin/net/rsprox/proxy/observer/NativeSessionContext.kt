package net.rsprox.proxy.observer

import net.rsprox.cache.resolver.LiveCacheResolver
import net.rsprox.observer.LoginSnapshot
import net.rsprox.proxy.config.JavConfig
import net.rsprox.proxy.target.ProxyTargetConfig
import net.rsprox.proxy.worlds.World
import net.rsprox.proxy.worlds.WorldList
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.InetAddress
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** Resolves official metadata on consumer threads, while socket capture continues independently. */
internal class NativeSessionContext(
    private val config: () -> ProxyTargetConfig,
) : AutoCloseable {
    private val http = OkHttpClient.Builder().callTimeout(METADATA_TIMEOUT_SECONDS, TimeUnit.SECONDS).build()
    private val dns = Executors.newFixedThreadPool(12) { Thread(it, "Observed world DNS").apply { isDaemon = true } }
    private var metadata: Metadata? = null

    private class Metadata(
        val js5Revision: Int,
        val worlds: WorldList,
        val loadedAt: Long,
    ) {
        val addresses = HashMap<String, World>()
    }

    @Synchronized
    fun resolve(
        snapshot: LoginSnapshot,
        revision: Int,
    ): LoginSnapshot {
        val current =
            metadata?.takeIf { System.nanoTime() - it.loadedAt < REFRESH_NANOS } ?: load().also { metadata = it }
        val world = current.addresses[snapshot.worldHost] ?: resolveWorld(current, snapshot.worldHost)
        val js5Revision = minOf(revision, current.js5Revision)
        val master = LiveCacheResolver.fetchMasterIndex(world.host, GAME_PORT, js5Revision)
        return LoginSnapshot(
            snapshot.ciphers,
            world.id,
            world.host,
            world.properties,
            listOf(master),
            snapshot.cipherPaths,
            js5Revision,
            snapshot.incomingCipherIndex,
        )
    }

    private fun load(): Metadata {
        val config = config()
        val javConfig = JavConfig(String(fetch(OFFICIAL_CONFIG), Charsets.UTF_8))
        val worlds = WorldList(config, fetch(javConfig.getWorldListUrl()))
        return Metadata(javConfig.getRevision(), worlds, System.nanoTime())
    }

    private fun resolveWorld(
        metadata: Metadata,
        address: String,
    ): World {
        publishedWorld(metadata, address)?.let { return it.also { metadata.addresses[address] = it } }
        val tasks =
            metadata.worlds.map { world ->
                Callable {
                    runCatching { InetAddress.getAllByName(world.host).map { it.hostAddress }.toSet() }
                        .getOrDefault(emptySet()) to world
                }
            }
        val matches = ArrayList<World>()
        val resolved = HashMap<String, World>()
        val ambiguous = HashSet<String>()
        var completed = 0
        for (result in dns.invokeAll(tasks, WORLD_DNS_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            if (result.isCancelled) continue
            completed++
            val (addresses, world) = result.get()
            if (address in addresses) matches += world
            for (host in addresses) {
                val previous = resolved.putIfAbsent(host, world)
                if (previous != null && previous.id != world.id) ambiguous += host
            }
        }
        metadata.addresses.putAll(resolved.filterKeys { it !in ambiguous })
        require(matches.size == 1) {
            "Cannot uniquely resolve the native client's world from $address " +
                "(${matches.size} matches after $completed/${tasks.size} DNS lookups)."
        }
        return matches.single().also { metadata.addresses[address] = it }
    }

    private fun publishedWorld(
        metadata: Metadata,
        address: String,
    ): World? {
        val lookup =
            Callable {
                runCatching {
                    val peer = InetAddress.getByName(address)
                    val host = peer.canonicalHostName.trimEnd('.')
                    val world = metadata.worlds.singleOrNull { it.host.equals(host, ignoreCase = true) }
                    world?.takeIf { InetAddress.getAllByName(it.host).any { resolved -> resolved == peer } }
                }.getOrNull()
            }
        val result = dns.invokeAll(listOf(lookup), REVERSE_DNS_TIMEOUT_SECONDS, TimeUnit.SECONDS).single()
        return if (result.isCancelled) null else result.get()
    }

    private fun fetch(url: String): ByteArray =
        http.newCall(Request.Builder().url(url).build()).execute().use { response ->
            check(response.isSuccessful) { "Official client metadata request failed (${response.code})." }
            val bytes = checkNotNull(response.body).byteStream().readNBytes(MAX_METADATA_BYTES + 1)
            require(bytes.size <= MAX_METADATA_BYTES) { "Official client metadata response is too large." }
            bytes
        }

    override fun close() {
        dns.shutdownNow()
        http.dispatcher.cancelAll()
        http.dispatcher.executorService.shutdown()
        http.connectionPool.evictAll()
    }

    private companion object {
        const val OFFICIAL_CONFIG = "https://oldschool.config.runescape.com/jav_config.ws"
        const val GAME_PORT = 43594
        const val METADATA_TIMEOUT_SECONDS = 30L
        const val REVERSE_DNS_TIMEOUT_SECONDS = 15L
        const val WORLD_DNS_TIMEOUT_SECONDS = 30L
        const val MAX_METADATA_BYTES = 1024 * 1024
        const val REFRESH_NANOS = 5 * 60 * 1_000_000_000L
    }
}

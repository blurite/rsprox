package net.rsprox.proxy.rs3.observer

import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.cache.api.type.ClientScriptDefinitionProvider
import net.rsprox.cache.clientscript.RSProxArchiveClientScriptIndex
import net.rsprox.cache.rs3.Rs3LiveCacheResolver
import net.rsprox.observer.ObservedClient
import net.rsprox.observer.ObservedClientType
import net.rsprox.proxy.downloader.JagexNativeClientDownloader
import net.rsprox.proxy.rs3.Rs3ProtocolRevision
import net.rsprox.proxy.rs3.config.Rs3JavConfig
import net.rsprox.proxy.rs3.config.Rs3UpstreamTargets
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/** Definition snapshots are shared across observed clients with the same protocol variant. */
internal class Rs3ObservedResources : AutoCloseable {
    class Bundle(
        val revision: Int,
        val definitions: Rs3PacketDefinitions,
        val scripts: ClientScriptDefinitionProvider,
        val masterIndex: ByteArray,
        val lobby: Rs3UpstreamTargets,
    )

    private val bundles = ConcurrentHashMap<Int, Bundle>()
    private val http = OkHttpClient.Builder().callTimeout(15, TimeUnit.SECONDS).build()

    fun get(
        client: ObservedClient,
        major: Int,
    ): Bundle {
        val revision = Rs3ProtocolRevision.supported(Rs3ProtocolRevision.of(major, if (client.beta) 1 else 0).value)
        return bundles.computeIfAbsent(revision.value) {
            val url =
                when {
                    client.beta && client.type == ObservedClientType.RS3_VULKAN ->
                        JagexNativeClientDownloader.BETA_VULKAN_RS3_JAV_CONFIG_URL
                    client.beta -> JagexNativeClientDownloader.BETA_RS3_JAV_CONFIG_URL
                    client.type == ObservedClientType.RS3_VULKAN ->
                        JagexNativeClientDownloader.VULKAN_RS3_JAV_CONFIG_URL
                    else -> JagexNativeClientDownloader.DEFAULT_RS3_JAV_CONFIG_URL
                }
            val config =
                http.newCall(Request.Builder().url(url).build()).execute().use { response ->
                    check(response.isSuccessful) { "RS3 configuration request failed (${response.code})." }
                    val bytes = checkNotNull(response.body).byteStream().readNBytes(MAX_CONFIG_BYTES + 1)
                    require(bytes.size <= MAX_CONFIG_BYTES)
                    Rs3JavConfig(String(bytes, Charsets.ISO_8859_1))
                }
            require(config.getServerVersion() == major) { "RS3 client and definition service revisions differ." }
            val cache = Rs3LiveCacheResolver(config.captureJs5ConnectionInfo())
            val definitions = cache.loadPacketDefinitions()
            val scripts = RSProxArchiveClientScriptIndex.forRuneScape(major, cache.masterIndexSnapshot)
            scripts.preload()
            Bundle(
                revision.value,
                definitions,
                scripts,
                cache.masterIndexSnapshot.copyOf(),
                config.captureUpstreamTargets(),
            )
        }
    }

    override fun close() {
        http.dispatcher.cancelAll()
        http.dispatcher.executorService.shutdown()
        http.connectionPool.evictAll()
        bundles.clear()
    }

    private companion object {
        const val MAX_CONFIG_BYTES = 1024 * 1024
    }
}

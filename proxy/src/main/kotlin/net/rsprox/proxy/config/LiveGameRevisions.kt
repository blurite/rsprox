package net.rsprox.proxy.config

import net.rsprox.proxy.downloader.JagexNativeClientDownloader
import net.rsprox.proxy.rs3.config.Rs3JavConfig
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.nio.charset.Charset
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit

public data class LiveGameRevisions(
    public val oldSchool: Int?,
    public val runeScape: Int?,
    public val runeScapeBeta: Int? = null,
) {
    public companion object {
        private val client = OkHttpClient.Builder().callTimeout(5, TimeUnit.SECONDS).build()

        public fun fetch(): LiveGameRevisions {
            val oldSchool =
                CompletableFuture.supplyAsync {
                    readRevision(JavConfig.OFFICIAL_URL, Charsets.UTF_8) { JavConfig(it).getRevision() }
                }
            val runeScape =
                CompletableFuture.supplyAsync {
                    readRevision(JagexNativeClientDownloader.DEFAULT_RS3_JAV_CONFIG_URL, Charsets.ISO_8859_1) {
                        Rs3JavConfig(it).getServerVersion()
                    }
                }
            val runeScapeBeta =
                CompletableFuture.supplyAsync {
                    readRevision(JagexNativeClientDownloader.BETA_RS3_JAV_CONFIG_URL, Charsets.ISO_8859_1) {
                        Rs3JavConfig(it).getServerVersion()
                    }
                }
            return LiveGameRevisions(oldSchool.join(), runeScape.join(), runeScapeBeta.join())
        }

        private fun readRevision(
            url: String,
            charset: Charset,
            parse: (String) -> Int,
        ): Int? =
            try {
                val request = Request.Builder().url(url).build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return null
                    val config = response.peekBody(64 * 1024L).bytes().toString(charset)
                    parse(config).takeIf { it in 1..0xffff }
                }
            } catch (_: IOException) {
                null
            } catch (_: IllegalStateException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            }
    }
}

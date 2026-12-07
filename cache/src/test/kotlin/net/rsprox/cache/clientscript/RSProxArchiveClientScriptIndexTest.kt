package net.rsprox.cache.clientscript

import com.sun.net.httpserver.HttpServer
import net.rsprox.cache.Js5MasterIndex
import java.net.InetSocketAddress
import java.net.URI
import java.nio.file.Files
import java.security.MessageDigest
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals

class RSProxArchiveClientScriptIndexTest {
    @Test
    fun `reopens unchanged metadata with a HEAD and refreshes the same cache after a rewrite`() {
        Fixture().use { fixture ->
            assertEquals("script230", fixture.index().getClientScriptDefinition(230)?.name)
            assertEquals(listOf("GET"), fixture.requests.toList())

            assertEquals("script230", fixture.index().getClientScriptDefinition(230)?.name)
            assertEquals(listOf("GET", "HEAD"), fixture.requests.toList())

            fixture.publish("ca_task_requestactivetask", "boolean")
            val refreshed = fixture.index().getClientScriptDefinition(230)
            assertEquals("ca_task_requestactivetask", refreshed?.name)
            assertEquals("boolean", refreshed?.arguments?.single()?.type)
            assertEquals(listOf("GET", "HEAD", "HEAD", "GET"), fixture.requests.toList())
            assertEquals("ca_task_requestactivetask", fixture.index().getClientScriptDefinition(230)?.name)
            assertEquals("HEAD", fixture.requests.last())
        }
    }

    @Test
    fun `refreshes an open session once per interval without waiting on the lookup thread`() {
        Fixture(ClientScriptGame.RUNESCAPE).use { fixture ->
            val index = fixture.index()
            index.preload()
            fixture.publish("updated_script", "boolean")
            assertEquals("script230", index.getClientScriptDefinition(230)?.name)
            assertEquals(listOf("GET"), fixture.requests.toList())
            fixture.now += TimeUnit.MINUTES.toNanos(1)
            repeat(3) { assertEquals("script230", index.getClientScriptDefinition(230)?.name) }
            assertEquals(1, fixture.pending.size)
            assertEquals(listOf("GET"), fixture.requests.toList())

            fixture.pending.removeFirst().run()
            assertEquals("updated_script", index.getClientScriptDefinition(230)?.name)
            assertEquals(listOf("GET", "HEAD", "GET"), fixture.requests.toList())
        }
    }

    @Test
    fun `keeps the previous definitions offline and when a replacement is invalid`() {
        Fixture().use { fixture ->
            fixture.index().preload()
            fixture.status = 503
            assertEquals("script230", fixture.index().getClientScriptDefinition(230)?.name)
            assertEquals(listOf("GET", "HEAD"), fixture.requests.toList())

            fixture.status = 200
            fixture.body = "{}".toByteArray()
            assertEquals("script230", fixture.index().getClientScriptDefinition(230)?.name)
            assertEquals(listOf("GET", "HEAD", "HEAD", "GET"), fixture.requests.toList())
            fixture.status = 503
            assertEquals("script230", fixture.index().getClientScriptDefinition(230)?.name)
        }
    }

    private class Fixture(private val game: ClientScriptGame = ClientScriptGame.OLD_SCHOOL) : AutoCloseable {
        private val master = Js5MasterIndex(243, byteArrayOf(1, 2, 3))
        private val directory = Files.createTempDirectory("rsprox-script-index-test")
        private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val requests = CopyOnWriteArrayList<String>()
        val pending = ArrayDeque<Runnable>()
        var now = 0L

        @Volatile
        var status = 200

        @Volatile
        var body = payload("script230", "int")

        init {
            val path = listOf("clientscripts", game.namespace, master.sha256(), "index.json")
                .filter(String::isNotEmpty).joinToString("/", prefix = "/")
            server.createContext(path) { exchange ->
                try {
                    requests.add(exchange.requestMethod)
                    val content = body
                    exchange.responseHeaders.add("x-amz-meta-runearchive-sha256", checksum(content))
                    if (exchange.requestMethod == "HEAD" || status != 200) {
                        exchange.sendResponseHeaders(status, -1)
                    } else {
                        exchange.sendResponseHeaders(status, content.size.toLong())
                        exchange.responseBody.write(content)
                    }
                } finally {
                    exchange.close()
                }
            }
            server.start()
        }

        fun index() = RSProxArchiveClientScriptIndex(
            master, game, directory, URI("http://127.0.0.1:${server.address.port}/"), { now }, { pending.addLast(it) },
        )

        fun publish(name: String, argumentType: String) {
            body = payload(name, argumentType)
        }

        private fun payload(name: String, argumentType: String): ByteArray = """
            {
                "version":1,"kind":"clientscript-index","game":"${game.archiveGame}","revision":243,
                "masterIndexSha256":"${master.sha256()}","scriptCount":1,
                "scripts":{"230":{"type":"clientscript","name":"$name",
                    "arguments":[{"type":"$argumentType","name":"value"}],"returnTypes":[]}}
            }
        """.trimIndent().toByteArray()

        @OptIn(ExperimentalStdlibApi::class)
        private fun checksum(bytes: ByteArray) = MessageDigest.getInstance("SHA-256").digest(bytes).toHexString()

        override fun close() {
            server.stop(0)
            directory.toFile().deleteRecursively()
        }
    }
}

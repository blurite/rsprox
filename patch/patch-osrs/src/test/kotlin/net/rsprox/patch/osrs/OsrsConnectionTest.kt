package net.rsprox.patch.osrs

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.nio.ByteBuffer
import java.nio.charset.StandardCharsets.ISO_8859_1
import java.nio.file.Files
import java.nio.file.Path
import java.security.KeyPairGenerator
import java.security.interfaces.RSAPublicKey
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

internal class OsrsConnectionTest {
    @Test
    fun `native clients use their assigned socket in live and replay modes`() {
        val platform =
            when {
                System.getProperty("os.name").startsWith("Windows") -> OsrsPlatform.WINDOWS
                System.getProperty("os.name").startsWith("Mac") -> OsrsPlatform.MACOS
                else -> error("The native client probe requires a Windows or macOS desktop")
            }
        val revisions =
            System
                .getProperty(
                    "rsprox.osrs.runtimeRevisions",
                    "",
                ).split(',')
                .filter(String::isNotBlank)
                .toSet()
        val fixtures =
            pinnedOsrsFixtures().filter {
                it.platform == platform &&
                    (revisions.isEmpty() || it.revision in revisions)
            }
        check(fixtures.isNotEmpty() && (revisions.isEmpty() || fixtures.map { it.revision }.toSet() == revisions)) {
            "Requested revisions must be pinned for $platform"
        }
        val config = Path.of(checkNotNull(System.getProperty("rsprox.osrs.runtimeJavConfig")))
        val stock = Files.readString(config, ISO_8859_1)
        val rsa =
            KeyPairGenerator
                .getInstance(
                    "RSA",
                ).apply { initialize(1024) }
                .generateKeyPair()
                .public as RSAPublicKey
        val modulus = rsa.modulus.toString(16)
        val failures = mutableListOf<String>()
        for (fixture in fixtures) {
            for (route in routesFor(fixture)) {
                try {
                    verify(fixture, route, stock, modulus)
                    println("PASS $fixture $route: JS5 on the assigned socket")
                } catch (failure: Exception) {
                    failures += "$fixture $route: ${failure.message}"
                } catch (failure: AssertionError) {
                    failures += "$fixture $route: ${failure.message}"
                }
            }
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    private fun routesFor(fixture: OsrsFixture): List<Route> =
        if (fixture.platform == OsrsPlatform.WINDOWS && fixture.revision in stockLiveHostRevisions) {
            routes.map { route -> if (route.replay) route else route.copy(stockHost = true) }
        } else {
            routes
        }

    private fun verify(
        fixture: OsrsFixture,
        route: Route,
        stockConfig: String,
        modulus: String,
    ) {
        val workingDirectory = Files.createTempDirectory("osrs-connection-")
        var probeFailure: Throwable? = null
        try {
            val address = InetAddress.getByName(route.host)
            openAssignedSocket(address, route.world).use { game ->
                val http = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
                try {
                    val url = "http://127.0.0.1:${http.address.port}"
                    val options =
                        OsrsPatchOptions(
                            "$url/javconfig.ws",
                            "$url/worldlist.ws",
                            modulus,
                            game.localPort,
                            if (route.stockHost) OsrsHostPolicy.ORIGINAL else OsrsHostPolicy.LOOPBACK,
                            clientName = if (route.replay) "Replay ${fixture.revision}" else null,
                        )
                    val config = createConfig(stockConfig, fixture.wireRevision, "$url/worldlist.ws", route, url)
                    val configRequested = serveConfig(http, config, route)
                    val executable = prepareClient(fixture, workingDirectory, options)
                    startOsrsProbeClient(fixture.platform, executable, workingDirectory).use { client ->
                        try {
                            if (route.retry) verifyHandshake(game, fixture.wireRevision, acknowledge = false)
                            verifyHandshake(game, fixture.wireRevision, acknowledge = true)
                            assertTrue(configRequested.get(), "The client did not request its local javconfig")
                        } catch (failure: Exception) {
                            throw IllegalStateException(
                                "${failure.message} at ${route.host}:${game.localPort} " +
                                    "(config requested=${configRequested.get()}, client ${client.status()})",
                                failure,
                            )
                        }
                    }
                } finally {
                    http.stop(0)
                }
            }
        } catch (failure: Throwable) {
            probeFailure = failure
            throw failure
        } finally {
            try {
                deleteWorkingDirectory(workingDirectory)
            } catch (cleanupFailure: IOException) {
                if (probeFailure == null) throw cleanupFailure
                probeFailure.addSuppressed(cleanupFailure)
            }
        }
    }

    private fun openAssignedSocket(
        address: InetAddress,
        world: Int,
    ): ServerSocket {
        val forbidden = setOf(43594, 443, 40000 + world, 50000 + world)
        repeat(5) {
            val socket = ServerSocket(0, 4, address)
            if (socket.localPort !in forbidden) {
                socket.soTimeout = 15000
                return socket
            }
            socket.close()
        }
        error("Unable to allocate a port distinct from the original client routes")
    }

    private fun serveConfig(
        server: HttpServer,
        config: String,
        route: Route,
    ): AtomicBoolean {
        val configRequested = AtomicBoolean()
        server.createContext("/javconfig.ws") { exchange ->
            respond(exchange, "text/plain; charset=ISO-8859-1", config.toByteArray(ISO_8859_1))
            configRequested.set(true)
        }
        server.createContext("/worldlist.ws") { exchange ->
            respond(exchange, "application/octet-stream", worldList(route))
        }
        server.start()
        return configRequested
    }

    private fun respond(
        exchange: HttpExchange,
        contentType: String,
        body: ByteArray,
    ) {
        try {
            exchange.responseHeaders.set("Content-Type", contentType)
            exchange.sendResponseHeaders(200, body.size.toLong())
            exchange.responseBody.write(body)
        } finally {
            exchange.close()
        }
    }

    private fun worldList(route: Route): ByteArray {
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).use { output ->
            output.writeInt(0)
            output.writeShort(1)
            output.writeShort(route.world)
            output.writeInt(0)
            output.writeBytes(route.host)
            output.writeByte(0)
            output.writeBytes("Local OSRS test")
            output.writeByte(0)
            output.writeByte(0)
            output.writeShort(0)
        }
        return bytes.toByteArray().also { ByteBuffer.wrap(it).putInt(it.size - Int.SIZE_BYTES) }
    }

    private fun createConfig(
        stock: String,
        revision: Int,
        worldListUrl: String,
        route: Route,
        localHttp: String,
    ): String {
        var config = stock
        val values =
            mapOf(
                "codebase" to "http://${route.host}/",
                "param=3" to "false",
                "param=5" to "0",
                "param=11" to "$localHttp/auth/",
                "param=12" to route.world.toString(),
                "param=15" to (if (route.replay) "4" else "0"),
                "param=17" to worldListUrl,
                "param=22" to "$localHttp/auth/",
                "param=25" to revision.toString(),
            )
        for ((key, replacement) in values) {
            val line = Regex("(?m)^${Regex.escape(key)}=[^\\r\\n]*")
            check(line.containsMatchIn(config)) { "Test javconfig is missing $key" }
            config = line.replaceFirst(config, "$key=$replacement")
        }
        return config
    }

    private fun prepareClient(
        fixture: OsrsFixture,
        work: Path,
        options: OsrsPatchOptions,
    ): Path {
        if (fixture.platform == OsrsPlatform.WINDOWS) {
            for (name in listOf("discord_game_sdk.dll", "GFSDK_SSAO.win64.dll")) {
                val companion = fixture.directory.resolve(name)
                if (fixture.revision == "216.1") {
                    check(
                        Files.isRegularFile(companion),
                    ) { "Windows 216.1 requires its original $name beside the fixture" }
                }
                if (Files.isRegularFile(companion)) Files.copy(companion, work.resolve(name))
            }
            val result = OsrsPatcher.patch(fixture.readExecutable(), options)
            return Files.write(work.resolve("osclient.exe"), result.bytes)
        }
        val stockApp = fixture.directory.resolve("osclient.app")
        fixture.readExecutable(stockApp.resolve("Contents/MacOS/osclient"))
        val staged = work.resolve("osclient.app")
        OsrsMacApplication.stage(stockApp, staged, options)
        runCodesign("--force", "--sign", "-", staged.toString())
        runCodesign("--verify", "--strict", staged.toString())
        return staged.resolve("Contents/MacOS/osclient")
    }

    private fun runCodesign(vararg arguments: String) {
        val process = ProcessBuilder(listOf("/usr/bin/codesign", *arguments)).inheritIO().start()
        if (!process.waitFor(10, TimeUnit.SECONDS)) {
            process.destroyForcibly()
            error("codesign timed out")
        }
        check(process.exitValue() == 0) { "codesign exited with ${process.exitValue()}" }
    }

    private fun verifyHandshake(
        listener: ServerSocket,
        revision: Int,
        acknowledge: Boolean,
    ) {
        listener.accept().use { socket ->
            socket.soTimeout = 5000
            val handshake = socket.getInputStream().readNBytes(5)
            assertEquals(5, handshake.size, "Truncated JS5 handshake")
            assertEquals(15, handshake[0].toInt(), "Expected the JS5 startup opcode")
            assertEquals(revision, ByteBuffer.wrap(handshake, 1, 4).getInt(), "Unexpected client revision")
            if (acknowledge) {
                socket.getOutputStream().write(0)
                assertTrue(socket.getInputStream().read() >= 0, "No JS5 follow-up after the success reply")
            }
        }
    }

    @OptIn(ExperimentalPathApi::class)
    private fun deleteWorkingDirectory(directory: Path) {
        repeat(20) { attempt ->
            try {
                directory.deleteRecursively()
                return
            } catch (locked: IOException) {
                if (attempt == 19) throw locked
                Thread.sleep(250)
            }
        }
    }

    private data class Route(
        val world: Int,
        val replay: Boolean,
        val retry: Boolean,
        val stockHost: Boolean = false,
    ) {
        val host: String
            get() = if (stockHost) "127.0.0.1" else "127.${world ushr 8}.${world and 255}.${if (replay) 100 else 12}"

        override fun toString(): String =
            "${if (replay) "replay" else "live"} world $world on $host${if (retry) " retry" else ""}"
    }

    private companion object {
        private val stockLiveHostRevisions = setOf("213.2.0", "213.3.0", "214.1.0", "214.3.0", "215.1")
        val routes =
            listOf(
                Route(301, replay = false, retry = false),
                Route(1000, replay = true, retry = true),
                Route(513, replay = true, retry = false),
            )
    }
}

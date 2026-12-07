package net.rsprox.cache.clientscript

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.module.kotlin.readValue
import com.github.michaelbull.logging.InlineLogger
import net.rsprox.cache.CLIENTSCRIPT_INDEXES_DIRECTORY
import net.rsprox.cache.Js5MasterIndex
import net.rsprox.cache.api.type.ClientScriptArgument
import net.rsprox.cache.api.type.ClientScriptDefinition
import net.rsprox.cache.api.type.ClientScriptDefinitionProvider
import net.rsprox.cache.util.mapper
import java.net.HttpURLConnection
import java.net.URI
import java.nio.ByteBuffer
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.io.path.isRegularFile

public class RSProxArchiveClientScriptIndex internal constructor(
    private val masterIndex: Js5MasterIndex,
    private val game: ClientScriptGame,
    directory: Path,
    archiveBase: URI,
    private val nanoTime: () -> Long,
    private val executor: Executor,
) : ClientScriptDefinitionProvider {
    public constructor(
        masterIndex: Js5MasterIndex,
        game: ClientScriptGame = ClientScriptGame.OLD_SCHOOL,
    ) : this(masterIndex, game, CLIENTSCRIPT_INDEXES_DIRECTORY, URI(ARCHIVE_BASE_URL), System::nanoTime, refreshExecutor)

    private val sha256 = masterIndex.sha256()
    private val path = directory.resolve(game.namespace).resolve(sha256).resolve(INDEX_FILE)
    private val archiveUri = archiveBase.resolve(
        listOf("clientscripts", game.namespace, sha256, INDEX_FILE).filter(String::isNotEmpty).joinToString("/"),
    )
    private val refreshing = AtomicBoolean()

    @Volatile
    private var current: ScriptIndex? = null

    @Volatile
    private var lastChecked = 0L

    private val initialLoad by lazy {
        current = refresh(readCached())
        lastChecked = nanoTime()
    }

    override fun getClientScriptDefinition(id: Int): ClientScriptDefinition? {
        preload()
        return current?.scripts?.get(id)
    }

    /** Resolve on the launch/transcription worker, not the relay event loop or Swing thread. */
    public fun preload() {
        initialLoad
        if (nanoTime() - lastChecked < REFRESH_INTERVAL_NANOS || !refreshing.compareAndSet(false, true)) return

        // Continue using the current definitions while an active session revalidates them.
        executor.execute {
            try {
                current = refresh(current)
            } finally {
                lastChecked = nanoTime()
                refreshing.set(false)
            }
        }
    }

    private fun readCached(): ScriptIndex? {
        if (!path.isRegularFile()) return null
        return try {
            parse(Files.readAllBytes(path))
        } catch (error: Exception) {
            logger.warn(error) { "Ignoring invalid cached clientscript index at $path" }
            null
        }
    }

    private fun refresh(cached: ScriptIndex?): ScriptIndex? = try {
        // The game cache's SHA stays the same when the dump's script metadata is rewritten.
        val unchanged = cached != null && request("HEAD") { it.getHeaderField(CHECKSUM_HEADER) }
            .equals(cached.checksum, ignoreCase = true)
        if (unchanged) cached else download()
    } catch (error: Exception) {
        logger.warn(error) {
            "Unable to refresh RSProx Archive clientscript index for revision ${masterIndex.revision} and master index $sha256"
        }
        cached
    }

    private fun download(): ScriptIndex = request("GET") { connection ->
        val bytes = connection.inputStream.use { it.readBytes() }
        val index = parse(bytes)
        val expected = connection.getHeaderField(CHECKSUM_HEADER)
        require(expected == null || expected.equals(index.checksum, ignoreCase = true)) {
            "Clientscript index checksum does not match the archive response"
        }
        try {
            Files.createDirectories(path.parent)
            val temporary = Files.createTempFile(path.parent, ".clientscript-", ".tmp")
            try {
                Files.write(temporary, bytes)
                Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            } finally {
                Files.deleteIfExists(temporary)
            }
        } catch (error: Exception) {
            logger.warn(error) { "Unable to save refreshed clientscript index at $path" }
        }
        index
    }

    private inline fun <T> request(method: String, read: (HttpURLConnection) -> T): T {
        val connection = archiveUri.toURL().openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = if (method == "HEAD") REVALIDATE_TIMEOUT_MS else CONNECT_TIMEOUT_MS
            connection.readTimeout = if (method == "HEAD") REVALIDATE_TIMEOUT_MS else READ_TIMEOUT_MS
            check(connection.responseCode == HttpURLConnection.HTTP_OK) {
                "$method $archiveUri returned HTTP ${connection.responseCode}"
            }
            return read(connection)
        } finally {
            connection.disconnect()
        }
    }

    @OptIn(ExperimentalStdlibApi::class)
    private fun parse(bytes: ByteArray): ScriptIndex {
        val index = mapper.readValue<ArchivedClientScriptIndex>(bytes)
        require(index.version == INDEX_VERSION && index.kind == INDEX_KIND) {
            "Unsupported clientscript index schema ${index.kind} version ${index.version}"
        }
        require(index.game == game.archiveGame) { "Unexpected clientscript index game: ${index.game}" }
        // Don't allow this check as it breaks during revision transitions.
        // require(index.revision == masterIndex.revision) {
        //     "Clientscript index revision ${index.revision} does not match cache revision ${masterIndex.revision}"
        // }
        require(index.masterIndexSha256.equals(sha256, ignoreCase = true)) {
            "Clientscript index master SHA ${index.masterIndexSha256} does not match $sha256"
        }
        require(index.scriptCount == index.scripts.size) {
            "Clientscript index scriptCount=${index.scriptCount} but scripts contains ${index.scripts.size} entries"
        }
        val scripts = index.scripts.mapKeys { (id, _) -> id.toInt() }.mapValues { (_, definition) ->
            ClientScriptDefinition(
                type = definition.type,
                name = definition.name,
                arguments =
                    definition.arguments.map { argument ->
                        ClientScriptArgument(argument.type, argument.name)
                    },
                returnTypes = definition.returnTypes,
            )
        }
        return ScriptIndex(MessageDigest.getInstance("SHA-256").digest(bytes).toHexString(), scripts)
    }

    private data class ScriptIndex(
        val checksum: String,
        val scripts: Map<Int, ClientScriptDefinition>,
    )

    public companion object {
        /** RS3 live snapshots and recording headers contain the uncompressed master index. */
        public fun forRuneScape(
            revision: Int,
            masterIndex: ByteArray,
        ): RSProxArchiveClientScriptIndex {
            require(masterIndex.isNotEmpty()) { "Missing RS3 master index for clientscript metadata" }
            // OpenRS2/RSProx Archive identify the complete, uncompressed JS5 container (type + length + data).
            val container =
                ByteBuffer
                    .allocate(5 + masterIndex.size)
                    .put(0.toByte())
                    .putInt(masterIndex.size)
                    .put(masterIndex)
                    .array()
            return RSProxArchiveClientScriptIndex(Js5MasterIndex(revision, container), ClientScriptGame.RUNESCAPE)
        }

        private const val ARCHIVE_BASE_URL: String = "https://archive.rsprox.net/"
        private const val CHECKSUM_HEADER = "x-amz-meta-runearchive-sha256"
        private const val INDEX_FILE: String = "index.json"
        private const val INDEX_VERSION: Int = 1
        private const val INDEX_KIND: String = "clientscript-index"
        private const val CONNECT_TIMEOUT_MS: Int = 8_000
        private const val READ_TIMEOUT_MS: Int = 30_000
        private const val REVALIDATE_TIMEOUT_MS: Int = 3_000
        private val REFRESH_INTERVAL_NANOS = TimeUnit.MINUTES.toNanos(1)
        private val refreshExecutor = Executors.newFixedThreadPool(2) { task ->
            Thread(task, "rsprox-clientscript-refresh").apply { isDaemon = true }
        }
        private val logger = InlineLogger()
    }
}

@JsonIgnoreProperties(ignoreUnknown = true)
private data class ArchivedClientScriptIndex(
    val version: Int,
    val kind: String,
    val game: String,
    val revision: Int,
    val masterIndexSha256: String,
    val scriptCount: Int,
    val scripts: Map<String, ArchivedClientScriptDefinition>,
)

@JsonIgnoreProperties(ignoreUnknown = true)
private data class ArchivedClientScriptDefinition(
    val type: String,
    val name: String,
    val arguments: List<ArchivedClientScriptArgument>,
    val returnTypes: List<String>,
)

@JsonIgnoreProperties(ignoreUnknown = true)
private data class ArchivedClientScriptArgument(
    val type: String,
    val name: String,
)

package net.rsprox.proxy.binary

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.github.michaelbull.logging.InlineLogger
import net.rsprox.proxy.worlds.WorldFlag
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.FileVisitResult
import java.nio.file.Files
import java.nio.file.LinkOption.NOFOLLOW_LINKS
import java.nio.file.Path
import java.nio.file.SimpleFileVisitor
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import java.nio.file.attribute.BasicFileAttributes
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

public enum class RecordingWorldMembership {
    MEMBERS,
    FREE_TO_PLAY,
    UNKNOWN,
}

public data class RecordingHeader(
    public val startedAt: Long,
    public val worldId: Int,
    public val worldActivity: String,
    public val worldHost: String,
    public val revision: Int,
    public val subRevision: Int,
    public val rs3: Boolean,
    public val membership: RecordingWorldMembership? = null,
)

public data class RecordingEntry(
    public val relativePath: String,
    public val size: Long,
    public val modifiedAt: Long,
    public val header: RecordingHeader?,
    public val serverTicks: Long? = null,
    public val displayName: String? = null,
    public val issue: String? = null,
)

public data class RecordingCatalogSnapshot(
    public val entries: List<RecordingEntry> = emptyList(),
    public val refreshing: Boolean = true,
    public val issue: String? = null,
    public val activePaths: Set<Path> = emptySet(),
)

/** Local, rebuildable metadata for the recording browser. Disk and decoder work stays on one worker. */
public class RecordingCatalog internal constructor(
    private val root: Path,
    private val index: Path,
    private val loadHeader: (Path) -> BinaryHeader = ::readBinaryHeader,
    private val activeRecordings: () -> Set<Path> = { emptySet() },
) : AutoCloseable {
    private val worker =
        Executors.newSingleThreadScheduledExecutor { task ->
            Thread(task, "recordings-index").apply {
                isDaemon = true
                priority = Thread.MIN_PRIORITY
            }
        }
    private val scanner = RecordingScanner()
    private var persistedEntries: List<RecordingEntry>? = null

    @Volatile
    public var snapshot: RecordingCatalogSnapshot = RecordingCatalogSnapshot()
        private set

    public fun start() {
        worker.scheduleWithFixedDelay(::refresh, 0, 15, TimeUnit.SECONDS)
    }

    override fun close() {
        worker.shutdownNow()
    }

    public fun pathFor(entry: RecordingEntry): Path = root.resolve(entry.relativePath)

    internal fun refresh() {
        val indexed = persistedEntries ?: load().also { snapshot = RecordingCatalogSnapshot(it) }
        try {
            val entries = discover(indexed)
            if (Thread.currentThread().isInterrupted) return
            val activePaths = activeRecordings()
            snapshot = snapshot.copy(activePaths = activePaths)
            publish(entries.values, refreshing = true)
            var lastPublished = System.nanoTime()
            var lastSaved = lastPublished

            fun publishProgress(force: Boolean = false) {
                val now = System.nanoTime()
                if (force || now - lastPublished >= PUBLISH_INTERVAL_NANOS) {
                    publish(entries.values, refreshing = true)
                    lastPublished = now
                }
                if (now - lastSaved >= CHECKPOINT_NANOS) {
                    save(snapshot.entries.filter { it.header != null || it.issue != null })
                    lastSaved = now
                }
            }

            val unread =
                entries.values
                    .filter { entry ->
                        val header = entry.header
                        if (header == null) entry.issue == null else header.membership == null
                    }.sortedByDescending { it.modifiedAt }
            for ((position, entry) in unread.withIndex()) {
                if (Thread.currentThread().isInterrupted) return
                entries[entry.relativePath] = readHeader(entry)
                if (Thread.currentThread().isInterrupted) return
                publishProgress(force = position == 0)
            }
            if (unread.isNotEmpty()) publishProgress(force = true)

            val stableBefore = System.currentTimeMillis() - QUIET_PERIOD_MILLIS
            for (entry in snapshot.entries) {
                if (Thread.currentThread().isInterrupted) return
                val header = entry.header ?: continue
                if (entry.serverTicks != null || entry.modifiedAt > stableBefore) continue
                if (entry.issue != null && entry.issue != UNSUPPORTED_REVISION) continue
                if (pathFor(entry).normalize() in activePaths) continue
                entries[entry.relativePath] = enrich(entry, header)
                if (Thread.currentThread().isInterrupted) return
                publishProgress()
            }
            publish(entries.values, refreshing = false)
            save(snapshot.entries)
        } catch (error: Exception) {
            if (Thread.currentThread().isInterrupted) return
            logger.warn(error) { "Unable to refresh the recordings index" }
            snapshot =
                snapshot.copy(refreshing = false, issue = error.message ?: "Unable to refresh the recordings index")
        }
    }

    private fun discover(indexed: List<RecordingEntry>): MutableMap<String, RecordingEntry> {
        if (Files.notExists(root)) return mutableMapOf()
        val entries = indexed.associateByTo(mutableMapOf(), RecordingEntry::relativePath)
        val visited = mutableSetOf<String>()
        var lastPublished = System.nanoTime()
        Files.walkFileTree(
            root,
            object : SimpleFileVisitor<Path>() {
                override fun visitFile(
                    file: Path,
                    attrs: BasicFileAttributes,
                ): FileVisitResult {
                    val name = file.fileName.toString()
                    if (Thread.currentThread().isInterrupted) return FileVisitResult.TERMINATE
                    if (attrs.isRegularFile && !name.startsWith('.') && name.endsWith(".bin", ignoreCase = true)) {
                        val relativePath = root.relativize(file).toString()
                        visited += relativePath
                        if (entries[relativePath]?.matches(attrs) != true) {
                            entries[relativePath] =
                                RecordingEntry(
                                    relativePath,
                                    attrs.size(),
                                    attrs.lastModifiedTime().toMillis(),
                                    header = null,
                                )
                            val now = System.nanoTime()
                            if (snapshot.entries.isEmpty() || now - lastPublished >= PUBLISH_INTERVAL_NANOS) {
                                publish(entries.values, refreshing = true)
                                lastPublished = now
                            }
                        }
                    }
                    return FileVisitResult.CONTINUE
                }
            },
        )
        entries.keys.retainAll(visited)
        return entries
    }

    private fun readHeader(entry: RecordingEntry): RecordingEntry {
        return try {
            val header = loadHeader(pathFor(entry))
            require(header.headerVersion == BinaryHeader.HEADER_VERSION) {
                "Unsupported recording format ${header.headerVersion}"
            }
            val rs3 = header.isRuneScape3()
            val membership =
                when {
                    header.worldFlags and WorldFlag.MEMBERS.bitflag != 0 -> RecordingWorldMembership.MEMBERS
                    // RS3 captures without a world list write zero flags, location and an empty activity.
                    rs3 && header.worldFlags == 0 && header.worldLocation == 0 && header.worldActivity.isEmpty() ->
                        RecordingWorldMembership.UNKNOWN
                    else -> RecordingWorldMembership.FREE_TO_PLAY
                }
            entry.copy(
                header =
                    entry.header?.copy(membership = membership) ?: RecordingHeader(
                        header.timestamp,
                        header.worldId,
                        header.worldActivity,
                        header.worldHost,
                        header.revision,
                        header.subRevision,
                        rs3,
                        membership,
                    ),
            )
        } catch (error: Exception) {
            val cached = entry.header
            if (cached != null) return entry.copy(header = cached.copy(membership = RecordingWorldMembership.UNKNOWN))
            entry.copy(issue = "Unable to read header (${error.message ?: error.javaClass.simpleName})")
        }
    }

    private fun enrich(
        entry: RecordingEntry,
        header: RecordingHeader,
    ): RecordingEntry {
        if (!scanner.supports(header)) return entry.copy(issue = UNSUPPORTED_REVISION)
        val file = pathFor(entry)
        return try {
            val result = scanner.scan(file)
            if (!entry.matches(
                    Files.readAttributes(file, BasicFileAttributes::class.java, NOFOLLOW_LINKS),
                )
            ) {
                return entry
            }
            entry.copy(
                header = header.copy(startedAt = result.startedAt),
                serverTicks = result.serverTicks,
                displayName = result.displayName,
                issue = null,
            )
        } catch (error: IOException) {
            // A capture may have been replaced or moved while scanning; reconcile it on the next pass.
            entry
        } catch (error: Exception) {
            entry.copy(issue = "Unable to read packet stream (${error.message ?: error.javaClass.simpleName})")
        }
    }

    private fun RecordingEntry.matches(attrs: BasicFileAttributes): Boolean =
        attrs.isRegularFile && size == attrs.size() && modifiedAt == attrs.lastModifiedTime().toMillis()

    private fun load(): List<RecordingEntry> {
        if (Files.notExists(index)) return emptyList()
        return try {
            val file = Files.newInputStream(index).use { mapper.readValue<IndexFile>(it) }
            if (file.version != INDEX_VERSION) return emptyList()
            file.entries
                .filter { entry ->
                    val relative = Path.of(entry.relativePath)
                    relative.root == null && !relative.startsWith("..") && relative.normalize() == relative
                }.also { persistedEntries = it }
        } catch (error: Exception) {
            logger.warn(error) { "Unable to load the recordings index; rebuilding it" }
            emptyList()
        }
    }

    private fun save(entries: List<RecordingEntry>) {
        if (persistedEntries == entries) return
        Files.createDirectories(index.parent)
        val temp = Files.createTempFile(index.parent, ".recordings-index-", ".tmp")
        try {
            Files.newOutputStream(temp).use { mapper.writeValue(it, IndexFile(INDEX_VERSION, entries)) }
            try {
                Files.move(temp, index, ATOMIC_MOVE, REPLACE_EXISTING)
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(temp, index, REPLACE_EXISTING)
            }
            persistedEntries = entries
        } finally {
            Files.deleteIfExists(temp)
        }
    }

    private fun publish(
        entries: Collection<RecordingEntry>,
        refreshing: Boolean,
    ) {
        snapshot = snapshot.copy(entries = sorted(entries), refreshing = refreshing, issue = null)
    }

    private fun sorted(entries: Collection<RecordingEntry>): List<RecordingEntry> =
        entries.sortedWith(
            compareByDescending<RecordingEntry> { it.header?.startedAt }
                .thenByDescending { it.modifiedAt }
                .thenBy { it.relativePath },
        )

    private data class IndexFile(
        val version: Int,
        val entries: List<RecordingEntry>,
    )

    private companion object {
        const val INDEX_VERSION = 1
        const val QUIET_PERIOD_MILLIS = 20_000L
        const val UNSUPPORTED_REVISION = "Unsupported protocol revision"
        val PUBLISH_INTERVAL_NANOS = TimeUnit.SECONDS.toNanos(1)
        val CHECKPOINT_NANOS = TimeUnit.SECONDS.toNanos(3)
        val mapper = jacksonObjectMapper()
        val logger = InlineLogger()
    }
}

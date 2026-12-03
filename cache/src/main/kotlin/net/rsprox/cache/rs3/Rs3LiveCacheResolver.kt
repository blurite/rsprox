package net.rsprox.cache.rs3

import com.github.michaelbull.logging.InlineLogger
import io.netty.buffer.Unpooled
import net.rsprox.cache.CACHES_DIRECTORY
import net.rsprox.cache.api.rs3.Rs3AppearanceItem
import net.rsprox.cache.api.rs3.Rs3GameLogEventDefinition
import net.rsprox.cache.api.rs3.Rs3Gameval
import net.rsprox.cache.api.rs3.Rs3Gamevals
import net.rsprox.cache.api.rs3.Rs3NpcDefinition
import net.rsprox.cache.api.rs3.Rs3PacketDefinitions
import net.rsprox.cache.api.rs3.Rs3QuickChatPhrase
import net.rsprox.cache.api.rs3.Rs3VarbitDefinition
import net.rsprox.cache.api.rs3.Rs3VariableDefinition
import net.rsprox.cache.api.rs3.Rs3VariableDomain
import net.rsprox.cache.dictionary.openrs2.CacheScope
import net.rsprox.cache.util.downloadOpenRs2Group
import org.openrs2.buffer.use
import org.openrs2.cache.Group
import org.openrs2.cache.Js5Compression
import org.openrs2.cache.Js5Index
import java.nio.ByteBuffer
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.CRC32

/** Resolves a live snapshot before gameplay. The resulting lookups never perform network I/O. */
public class Rs3LiveCacheResolver(
    private val info: Rs3Js5ConnectionInfo,
    private val directory: Path = CACHES_DIRECTORY.resolve("rs3-live"),
) {
    /** Exact uncompressed master index for the successfully loaded definition snapshot. */
    public var masterIndexSnapshot: ByteArray = ByteArray(0)
        private set

    public fun loadPacketDefinitions(onProgress: (String, Int, Int) -> Unit = { _, _, _ -> }): Rs3PacketDefinitions {
        require(info.revision in 950..952) { "Unsupported RS3 cache revision: ${info.revision}" }
        Rs3Js5Connection(info).use { connection ->
            onProgress("Loading cache indexes", 0, 0)
            val master = unpack(connection.get(255, 255))
            val cachePath = directory.toAbsolutePath().normalize()
            cachedSnapshot(cachePath, info.revision, master)?.let { definitions ->
                masterIndexSnapshot = master.copyOf()
                logger.info { "Reusing verified RS3 packet definitions for revision ${info.revision}" }
                return definitions
            }
            var groups = 0
            var downloads = 0
            val prefetched = HashMap<Rs3Js5Connection.Request, ByteArray>()
            val prefetch: (Int, List<Js5Index.MutableGroup>) -> Unit = { archive, entries ->
                val missing = LinkedHashMap<Rs3Js5Connection.Request, Js5Index.MutableGroup>()
                for (group in entries) {
                    val request = Rs3Js5Connection.Request(archive, group.id)
                    val cached = readCachedGroup(directory, archive, group.id, group.version, group.checksum)
                    if (cached == null) missing[request] = group else prefetched[request] = cached
                }
                connection.getAll(missing.keys.toList()) { request, bytes ->
                    val group = missing.getValue(request)
                    prefetched[request] = cacheGroup(directory, archive, group.id, group.version, group.checksum, bytes)
                    downloads++
                }
            }
            val snapshot =
                loadSnapshot(master, onProgress, prefetch) { archive, group, version, crc ->
                    if (Thread.currentThread().isInterrupted) {
                        throw InterruptedException(
                            "RS3 cache bootstrap interrupted",
                        )
                    }
                    groups++
                    prefetched.remove(Rs3Js5Connection.Request(archive, group))
                        ?: readGroup(directory, archive, group, version, crc) {
                            downloads++
                            connection.get(archive, group)
                        }
                }
            onProgress("Checking cache consistency", 0, 0)
            require(master.contentEquals(unpack(connection.get(255, 255)))) {
                "RS3 cache changed during bootstrap; please launch again"
            }
            masterIndexSnapshot = master.copyOf()
            if (snapshot.complete) {
                rememberSnapshot(CachedSnapshot(cachePath, info.revision, master, snapshot.definitions))
            }
            logger.info {
                "RS3 definition bootstrap: $downloads downloaded groups, ${groups - downloads} cached groups"
            }
            return snapshot.definitions
        }
    }

    public companion object {
        private val logger = InlineLogger()
        private const val PREFETCH_BATCH_SIZE = 16
        private const val RETAINED_SNAPSHOTS = 2
        private val snapshots = ArrayList<CachedSnapshot>(RETAINED_SNAPSHOTS)

        @Synchronized
        private fun cachedSnapshot(
            directory: Path,
            revision: Int,
            master: ByteArray,
        ): Rs3PacketDefinitions? {
            val index = snapshots.indexOfFirst { it.matches(directory, revision, master) }
            if (index < 0) return null
            val snapshot = snapshots.removeAt(index)
            snapshots.add(snapshot)
            return snapshot.definitions
        }

        @Synchronized
        private fun rememberSnapshot(snapshot: CachedSnapshot) {
            snapshots.removeIf { it.matches(snapshot.directory, snapshot.revision, snapshot.master) }
            if (snapshots.size == RETAINED_SNAPSHOTS) snapshots.removeAt(0)
            snapshots.add(snapshot)
        }

        /** Resolves exact recorded groups locally, then through OpenRS2, never from the current live cache. */
        public fun loadRecordedPacketDefinitions(
            revision: Int,
            masterIndex: ByteArray,
            directory: Path = CACHES_DIRECTORY.resolve("rs3-live"),
        ): Rs3PacketDefinitions {
            require(revision in 950..952) { "Unsupported recorded RS3 revision: $revision" }
            return loadSnapshot(masterIndex) { archive, group, version, crc ->
                readGroup(directory, archive, group, version, crc) {
                    logger.debug {
                        "Downloading recorded RS3 cache group $archive:$group (version $version) from OpenRS2"
                    }
                    try {
                        downloadOpenRs2Group(CacheScope.RuneScape, archive, group, version, crc)
                    } catch (error: Exception) {
                        throw IllegalStateException(
                            "Unable to obtain recorded RS3 cache group $archive:$group " +
                                "(revision $revision, version $version, checksum ${crc.toUInt().toString(16)}) " +
                                "from OpenRS2; no valid local copy is available",
                            error,
                        )
                    }
                }
            }.definitions
        }

        private fun readCachedGroup(
            directory: Path,
            archive: Int,
            group: Int,
            version: Int,
            crc: Int,
        ): ByteArray? {
            val path = directory.resolve("$archive/${group}_${version}_${crc.toUInt().toString(16)}.dat")
            if (Files.isRegularFile(path)) {
                val cached = Files.readAllBytes(path)
                if (checksum(cached) == crc) return cached
                logger.warn { "Ignoring corrupt RS3 cached group $archive:$group" }
            }
            return null
        }

        private fun readGroup(
            directory: Path,
            archive: Int,
            group: Int,
            version: Int,
            crc: Int,
            download: () -> ByteArray,
        ): ByteArray {
            readCachedGroup(directory, archive, group, version, crc)?.let { return it }
            return cacheGroup(directory, archive, group, version, crc, download())
        }

        private fun cacheGroup(
            directory: Path,
            archive: Int,
            group: Int,
            version: Int,
            crc: Int,
            bytes: ByteArray,
        ): ByteArray {
            val checksum = checksum(bytes)
            require(checksum == crc) {
                "RS3 cache checksum mismatch for $archive:$group (version $version): " +
                    "expected ${crc.toUInt().toString(16)}, got ${checksum.toUInt().toString(16)}"
            }
            val path = directory.resolve("$archive/${group}_${version}_${crc.toUInt().toString(16)}.dat")
            Files.createDirectories(path.parent)
            val temporary = Files.createTempFile(path.parent, "js5-", ".tmp")
            try {
                Files.write(temporary, bytes)
                try {
                    Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
                } catch (_: AtomicMoveNotSupportedException) {
                    Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING)
                }
            } finally {
                Files.deleteIfExists(temporary)
            }
            return bytes
        }

        private fun loadSnapshot(
            master: ByteArray,
            onProgress: (String, Int, Int) -> Unit = { _, _, _ -> },
            prefetch: (Int, List<Js5Index.MutableGroup>) -> Unit = { _, _ -> },
            readGroup: (Int, Int, Int, Int) -> ByteArray,
        ): LoadedSnapshot {
            val started = System.nanoTime()
            val metadata = ByteBuffer.wrap(master)
            val archiveCount = metadata.get().toInt() and 255
            require(archiveCount > 28 && metadata.remaining() >= archiveCount * 80) { "Truncated RS3 master index" }
            val archives =
                List(archiveCount) {
                    val crc = metadata.int
                    val version = metadata.int
                    metadata.position(metadata.position() + 72) // group count, length and Whirlpool digest
                    crc to version
                }

            fun index(archive: Int): Js5Index {
                val (crc, version) = archives[archive]
                val bytes = readGroup(255, archive, version, crc)
                return Unpooled.wrappedBuffer(unpack(bytes)).use { buffer ->
                    Js5Index.read(buffer).also {
                        require(it.version == version && !buffer.isReadable) { "Invalid RS3 archive index $archive" }
                    }
                }
            }

            fun files(
                archive: Int,
                group: Js5Index.MutableGroup,
            ): Map<Int, ByteArray> {
                val bytes = readGroup(archive, group.id, group.version, group.checksum)
                return Unpooled.wrappedBuffer(unpack(bytes)).use { data ->
                    val decoded = Group.unpack(data, group)
                    try {
                        decoded.mapValues { (_, value) ->
                            ByteArray(value.readableBytes()).also { value.readBytes(it) }
                        }
                    } finally {
                        decoded.values.forEach { it.release() }
                    }
                }
            }
            onProgress("Loading equipment defaults", 0, 0)
            val defaults = files(28, checkNotNull(index(28)[6]) { "Missing wear-position defaults group" })
            val slots = decodeWearPositions(checkNotNull(defaults[0]) { "Missing wear-position defaults file" })
            val items = HashMap<Int, ByteArray>()
            val itemIndex = index(19)
            onProgress("Loading item definitions", 0, itemIndex.size)
            logger.info { "Loading RS3 packet definitions: ${itemIndex.size} item groups (no model assets)" }
            var itemPosition = 0
            for (batch in itemIndex.toList().chunked(PREFETCH_BATCH_SIZE)) {
                prefetch(19, batch)
                for (group in batch) {
                    for ((file, bytes) in files(19, group)) {
                        require(file in 0..255) { "Invalid RS3 item file ID: $file" }
                        items[(group.id shl 8) or file] = bytes
                    }
                    onProgress("Loading item definitions", ++itemPosition, itemIndex.size)
                }
            }
            onProgress("Loading quickchat definitions", 0, 0)
            val phrases =
                files(24, checkNotNull(index(24)[1]) { "Missing quickchat phrases" })
                    .mapValues { (_, bytes) -> Rs3PacketDefinitionDecoder.phrase(bytes) }
            onProgress("Loading variable definitions", 0, 0)
            val configIndex = index(2)
            val gameLogEvents = configIndex[70]?.let { files(2, it) }.orEmpty()
            val varbits =
                files(2, checkNotNull(configIndex[69]) { "Missing varbit definitions" })
                    .mapValues { (_, bytes) -> Rs3PacketDefinitionDecoder.varbit(bytes) }
            val variables =
                Rs3VariableDomain.entries.associateWith { domain ->
                    files(2, checkNotNull(configIndex[domain.group]) { "Missing $domain definitions" })
                        .mapValues { (_, bytes) -> Rs3PacketDefinitionDecoder.variable(bytes) }
                }
            val npcs = HashMap<Int, ByteArray>()
            onProgress("Loading NPC definitions", 0, 0)
            val npcIndex = index(18)
            onProgress("Loading NPC definitions", 0, npcIndex.size)
            var npcPosition = 0
            for (batch in npcIndex.toList().chunked(PREFETCH_BATCH_SIZE)) {
                prefetch(18, batch)
                for (group in batch) {
                    for ((file, bytes) in files(18, group)) {
                        require(file in 0..127) { "Invalid RS3 NPC file ID: $file" }
                        npcs[(group.id shl 7) or file] = bytes
                    }
                    onProgress("Loading NPC definitions", ++npcPosition, npcIndex.size)
                }
            }
            var complete = true
            val gamevals =
                try {
                    val archive = Rs3GamevalDecoder.ARCHIVE
                    val metadata = archives.getOrNull(archive)
                    if (metadata == null || metadata == (0 to 0)) {
                        Rs3Gamevals.EMPTY
                    } else {
                        val gamevalIndex = index(archive)
                        val groups =
                            Rs3Gameval.entries.filter { it.group >= 0 }.mapNotNull { type ->
                                gamevalIndex[type.group]?.let { type to it }
                            }
                        val packs = mutableMapOf<Rs3Gameval, ByteArray>()
                        onProgress("Loading gamevals", 0, groups.size)
                        for (batch in groups.chunked(PREFETCH_BATCH_SIZE)) {
                            prefetch(archive, batch.map { it.second })
                            for ((type, group) in batch) {
                                packs[type] = unpack(readGroup(archive, group.id, group.version, group.checksum))
                                onProgress("Loading gamevals", packs.size, groups.size)
                            }
                        }
                        Rs3GamevalDecoder.decode(packs)
                    }
                } catch (exception: Exception) {
                    if (exception is InterruptedException) throw exception
                    complete = false
                    logger.warn(exception) { "Unable to load RS3 gamevals; displaying numeric IDs for this cache" }
                    Rs3Gamevals.EMPTY
                }
            logger.info {
                "RS3 packet cache ready: ${slots.size} slots, ${items.size} items, " +
                    "${npcs.size} NPCs, ${phrases.size} phrases, " +
                    "${(System.nanoTime() - started) / 1_000_000} ms"
            }
            return LoadedSnapshot(
                Snapshot(slots, items, phrases, variables, npcs, varbits, gameLogEvents, gamevals),
                complete,
            )
        }

        private data class LoadedSnapshot(
            val definitions: Rs3PacketDefinitions,
            val complete: Boolean,
        )

        private class CachedSnapshot(
            val directory: Path,
            val revision: Int,
            val master: ByteArray,
            val definitions: Rs3PacketDefinitions,
        ) {
            fun matches(
                directory: Path,
                revision: Int,
                master: ByteArray,
            ): Boolean = this.directory == directory && this.revision == revision && this.master.contentEquals(master)
        }

        private class Snapshot(
            override val equipmentSlotKinds: List<Int>,
            private val items: Map<Int, ByteArray>,
            private val phrases: Map<Int, Rs3QuickChatPhrase>,
            private val variables: Map<Rs3VariableDomain, Map<Int, Rs3VariableDefinition>>,
            private val npcs: Map<Int, ByteArray>,
            private val varbits: Map<Int, Rs3VarbitDefinition>,
            private val gameLogEvents: Map<Int, ByteArray>,
            override val gamevals: Rs3Gamevals,
        ) : Rs3PacketDefinitions {
            private val decodedNpcs = ConcurrentHashMap<Int, Rs3NpcDefinition>()
            private val decodedGameLogEvents = ConcurrentHashMap<Int, Rs3GameLogEventDefinition>()

            override fun getGameLogEvent(id: Int): Rs3GameLogEventDefinition =
                decodedGameLogEvents.computeIfAbsent(id) {
                    Rs3PacketDefinitionDecoder.gameLogEvent(
                        checkNotNull(gameLogEvents[id]) { "Missing RS3 game-log event definition $id" },
                    )
                }

            override fun getVarbit(id: Int): Rs3VarbitDefinition =
                checkNotNull(varbits[id]) { "Missing RS3 varbit definition $id" }

            override fun getNpc(id: Int): Rs3NpcDefinition =
                decodedNpcs.computeIfAbsent(id) {
                    Rs3NpcDefinitionDecoder.decode(id, checkNotNull(npcs[id]) { "Missing RS3 NPC definition $id" })
                }

            override fun getQuickChatPhrase(id: Int): Rs3QuickChatPhrase =
                checkNotNull(phrases[id]) { "Missing RS3 quickchat phrase $id" }

            override fun getVariableOrNull(
                domain: Rs3VariableDomain,
                id: Int,
            ): Rs3VariableDefinition? = variables[domain]?.get(id)

            private val decoded = ConcurrentHashMap<Int, Rs3AppearanceItem>()

            override fun getItem(id: Int): Rs3AppearanceItem = resolveItem(id, HashSet())

            private fun resolveItem(
                id: Int,
                resolving: MutableSet<Int>,
            ): Rs3AppearanceItem {
                decoded[id]?.let { return it }
                check(resolving.size < 64 && resolving.add(id)) { "Cyclic/deep RS3 item template at $id" }
                try {
                    val result =
                        Rs3AppearanceItemDecoder.decode(
                            id,
                            checkNotNull(items[id]) { "Missing RS3 item definition $id" },
                        ) { link -> resolveItem(link, resolving) }
                    return decoded.putIfAbsent(id, result) ?: result
                } finally {
                    resolving.remove(id)
                }
            }
        }

        private fun decodeWearPositions(bytes: ByteArray): List<Int> {
            val buffer = ByteBuffer.wrap(bytes)

            fun byte(): Int = buffer.get().toInt() and 255
            var slots: List<Int>? = null
            while (true) {
                when (val opcode = byte()) {
                    0 -> {
                        require(!buffer.hasRemaining()) { "Trailing wear-position defaults bytes" }
                        return checkNotNull(slots) { "Missing equipment-slot kinds in wear-position defaults" }
                    }
                    1 ->
                        slots =
                            List(byte()) { byte().also { require(it in 0..2) { "Unknown equipment-slot kind $it" } } }
                    3, 4 -> byte()
                    5, 6 -> repeat(byte()) { byte() }
                    else -> error("Unknown wear-position defaults opcode $opcode")
                }
            }
        }

        private fun checksum(bytes: ByteArray): Int = CRC32().apply { update(bytes) }.value.toInt()

        private fun unpack(bytes: ByteArray): ByteArray {
            require(bytes.size >= 5)
            if (bytes[0].toInt() != 0) {
                require(bytes.size >= 9 && ByteBuffer.wrap(bytes).getInt(5) in 0..64 * 1024 * 1024) {
                    "Excessive RS3 decompressed group size"
                }
            }
            return Unpooled.wrappedBuffer(bytes).use { compressed ->
                Js5Compression.uncompress(compressed).use { data ->
                    ByteArray(data.readableBytes()).also { data.readBytes(it) }
                }
            }
        }
    }
}

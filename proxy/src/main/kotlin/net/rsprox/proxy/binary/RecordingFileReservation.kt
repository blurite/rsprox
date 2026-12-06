package net.rsprox.proxy.binary

import java.nio.channels.FileChannel
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.FileAlreadyExistsException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Reserves a short recording name across writers until it is finalized or released.
 * Streaming writers fill [channel] and call [finish]; snapshot writers publish to [target]
 * and retain the partial-file marker until [close], including across reconnects.
 */
internal class RecordingFileReservation private constructor(
    val path: Path,
    val channel: FileChannel,
) : AutoCloseable {
    val target: Path = path.resolveSibling(path.fileName.toString().removeSuffix(".part"))
    private val released = AtomicBoolean()

    fun finish(incomplete: Boolean = false): Path {
        check(released.compareAndSet(false, true)) { "Recording reservation is already released." }
        channel.close()
        val destination =
            if (incomplete) {
                path.resolveSibling(path.fileName.toString().removeSuffix(".bin.part") + ".incomplete.bin")
            } else {
                target
            }
        try {
            Files.move(path, destination, StandardCopyOption.ATOMIC_MOVE)
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(path, destination)
        }
        return destination
    }

    override fun close() {
        if (!released.compareAndSet(false, true)) return
        try {
            channel.close()
        } finally {
            Files.deleteIfExists(path)
        }
    }

    companion object {
        fun create(
            directory: Path,
            fileName: String,
        ): RecordingFileReservation {
            Files.createDirectories(directory)
            val stem = fileName.removeSuffix(".bin")
            var number = 1
            while (true) {
                val name = if (number == 1) stem else "$stem-$number"
                number++

                fun occupied(): Boolean =
                    Files.exists(directory.resolve("$name.bin")) ||
                        Files.exists(directory.resolve("$name.incomplete.bin")) ||
                        Files.exists(directory.resolve(".$name.bin"))

                if (occupied()) continue
                val path = directory.resolve("$name.bin.part")
                val channel =
                    try {
                        FileChannel.open(path, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)
                    } catch (_: FileAlreadyExistsException) {
                        continue
                    }
                // Another writer may have finalized this name before our reservation was created.
                if (occupied()) {
                    channel.close()
                    Files.delete(path) // Only our newly-created, empty reservation.
                    continue
                }
                return RecordingFileReservation(path, channel)
            }
        }
    }
}

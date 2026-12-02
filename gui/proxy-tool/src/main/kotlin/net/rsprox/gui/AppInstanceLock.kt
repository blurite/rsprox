package net.rsprox.gui

import java.nio.channels.FileChannel
import java.nio.channels.FileLock
import java.nio.channels.OverlappingFileLockException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption.CREATE
import java.nio.file.StandardOpenOption.WRITE

internal object AppInstanceLock {
    // Keep ownership through proxy shutdown. The OS releases the lock when the process exits.
    private var lock: FileLock? = null

    @Synchronized
    fun tryAcquire(path: Path): Boolean {
        if (lock != null) return false

        Files.createDirectories(path.parent)
        val channel = FileChannel.open(path, CREATE, WRITE)
        try {
            lock = channel.tryLock()
            return lock != null
        } catch (_: OverlappingFileLockException) {
            return false
        } finally {
            if (lock == null) {
                channel.close()
            }
        }
    }
}

package net.rsprox.observer.macos

import java.nio.file.Path

internal object MacProtocol {
    const val MAGIC = 0x52534d43
    const val VERSION = 1
    const val MEMORY = 1
    const val CAPTURE = 2
    const val EXECUTABLE_MEMORY = 3
    const val READ = 1
    const val OK = 0
    const val PERMISSION = 1
    const val FAILED = 2
    const val PACKET = 3
    const val HEARTBEAT = 4
    const val READY = 5
    const val STOPPED = 6
    const val CAPTURE_LOSS = 7
    const val MAX_READ = 1024 * 1024
    const val MAX_PACKET = 1024 * 1024
    const val MAX_BUFFER = 64 * 1024 * 1024
    const val ACTIVATION_SOCKET = "Capture"
    val socket: Path = Path.of("/var/run/net.rsprox.observer.sock")
}
